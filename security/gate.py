#!/usr/bin/env python3
"""VEX policy gate: validates VEX documents and fails on unhandled HIGH/CRITICAL findings."""
import argparse
import json
import sys
from datetime import datetime, timezone
from pathlib import Path

# The policy. Change these numbers and sets to change the rules.
GATED = {"HIGH", "CRITICAL"}
MAX_DAYS = {"under_investigation": 14, "not_affected": 180}
STATUSES = {"not_affected", "affected", "fixed", "under_investigation"}
JUSTIFICATIONS = {
    "component_not_present",
    "vulnerable_code_not_present",
    "vulnerable_code_not_in_execute_path",
    "vulnerable_code_cannot_be_controlled_by_adversary",
    "inline_mitigations_already_exist",
}


def parse_time(value):
    return datetime.fromisoformat(value.replace("Z", "+00:00"))


def base_purl(purl):
    return purl.split("?")[0]


def statement_time(doc, st):
    return parse_time(st.get("timestamp") or doc["timestamp"])


def validate(doc, now):
    """Return a list of policy violations in one OpenVEX document."""
    errors = []
    if not doc.get("author"):
        errors.append("document has no author")
    for i, st in enumerate(doc.get("statements", [])):
        cve = st.get("vulnerability", {}).get("name")
        where = f"statement {i} ({cve})"
        status = st.get("status")
        if not cve:
            errors.append(f"{where}: no vulnerability name")
        if not st.get("products"):
            errors.append(f"{where}: no products")
        if status not in STATUSES:
            errors.append(f"{where}: invalid status {status!r}")
            continue
        if status == "not_affected":
            if st.get("justification") not in JUSTIFICATIONS:
                errors.append(f"{where}: not_affected needs a standard justification")
            if not st.get("impact_statement"):
                errors.append(f"{where}: not_affected needs evidence in impact_statement")
        if status == "affected" and not st.get("action_statement"):
            errors.append(f"{where}: affected needs an action_statement")
        if status in MAX_DAYS:
            age = (now - statement_time(doc, st)).days
            if age > MAX_DAYS[status]:
                errors.append(f"{where}: {status} is {age} days old, limit {MAX_DAYS[status]}")
    return errors


def latest_statement(doc, cve, purl):
    """Newest statement covering this vulnerability and package, or None."""
    matches = []
    for st in (doc or {}).get("statements", []):
        if st.get("vulnerability", {}).get("name") != cve:
            continue
        ids = []
        for product in st.get("products", []):
            subs = product.get("subcomponents")
            ids += [s.get("@id", "") for s in subs] if subs else [product.get("@id", "")]
        if base_purl(purl) in map(base_purl, ids):
            matches.append(st)
    return max(matches, key=lambda s: statement_time(doc, s), default=None)


def evaluate(report, doc):
    """Split a Trivy report (already VEX-filtered) into blocking, pending and suppressed."""
    blocking, pending, suppressed = [], [], []
    for result in report.get("Results") or []:
        for v in result.get("Vulnerabilities") or []:
            if v["Severity"] not in GATED:
                continue
            purl = v.get("PkgIdentifier", {}).get("PURL", "")
            st = latest_statement(doc, v["VulnerabilityID"], purl)
            line = f"{v['Severity']:8} {v['VulnerabilityID']:16} {v['PkgName']} {v['InstalledVersion']}"
            if st and st["status"] == "under_investigation":
                pending.append(line)
            else:
                reason = st["status"] if st else "no VEX statement"
                fix = v.get("FixedVersion") or "none listed"
                blocking.append(f"{line}  [{reason}; fixed in: {fix}]")
        for m in result.get("ExperimentalModifiedFindings") or []:
            f = m.get("Finding", {})
            if f.get("Severity") in GATED:
                suppressed.append(f"{f['Severity']:8} {f['VulnerabilityID']:16} {f['PkgName']}  [{m.get('Status')}]")
    # Paketo images list a jar twice (embedded SBOM and the file itself), so de-duplicate.
    return tuple(sorted(set(x)) for x in (blocking, pending, suppressed))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--reports", type=Path, required=True)
    ap.add_argument("--vex", type=Path, required=True)
    ap.add_argument("targets", nargs="+")
    args = ap.parse_args()
    now = datetime.now(timezone.utc)
    failed = False
    for target in args.targets:
        print(f"\n== {target}")
        report_path = args.reports / f"{target}.trivy.json"
        if not report_path.exists():
            print(f"  FAIL: missing scan report {report_path}")
            failed = True
            continue
        vex_path = args.vex / f"{target}.openvex.json"
        doc = json.loads(vex_path.read_text()) if vex_path.exists() else None
        errors = validate(doc, now) if doc else []
        blocking, pending, suppressed = evaluate(json.loads(report_path.read_text()), doc)
        for title, lines in (("POLICY ERROR", errors), ("BLOCKING", blocking),
                             ("under investigation", pending), ("suppressed by VEX", suppressed)):
            if lines:
                print(f"  {title}: {len(lines)}")
                for line in lines:
                    print(f"    {line}")
        failed = failed or bool(errors or blocking)
    print("\nGATE: " + ("FAIL" if failed else "PASS"))
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
