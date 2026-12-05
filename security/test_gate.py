import unittest
from datetime import datetime, timezone

import gate

NOW = datetime(2026, 12, 20, tzinfo=timezone.utc)
PURL = "pkg:maven/g/a@1.0"


def doc(status, when="2026-12-10T00:00:00Z", **extra):
    st = {"vulnerability": {"name": "CVE-1"}, "products": [{"@id": PURL}], "status": status, **extra}
    return {"author": "me", "timestamp": when, "statements": [st]}


def report(severity="HIGH", purl=PURL):
    return {"Results": [{"Vulnerabilities": [{
        "VulnerabilityID": "CVE-1", "PkgName": "g:a", "InstalledVersion": "1.0",
        "Severity": severity, "PkgIdentifier": {"PURL": purl}}]}]}


class GateTest(unittest.TestCase):
    def test_untriaged_blocks(self):
        self.assertEqual(len(gate.evaluate(report(), None)[0]), 1)

    def test_low_severity_ignored(self):
        self.assertEqual(gate.evaluate(report("MEDIUM"), None)[0], [])

    def test_duplicate_findings_count_once(self):
        r = report()
        r["Results"] *= 2
        self.assertEqual(len(gate.evaluate(r, None)[0]), 1)

    def test_under_investigation_is_pending(self):
        blocking, pending, _ = gate.evaluate(report(), doc("under_investigation"))
        self.assertEqual((len(blocking), len(pending)), (0, 1))

    def test_affected_blocks(self):
        self.assertEqual(len(gate.evaluate(report(), doc("affected"))[0]), 1)

    def test_statement_for_other_version_does_not_apply(self):
        r = report(purl="pkg:maven/g/a@2.0")
        self.assertEqual(len(gate.evaluate(r, doc("under_investigation"))[0]), 1)

    def test_investigation_expires(self):
        self.assertTrue(gate.validate(doc("under_investigation", "2026-11-01T00:00:00Z"), NOW))
        self.assertFalse(gate.validate(doc("under_investigation"), NOW))

    def test_not_affected_needs_justification_and_evidence(self):
        self.assertEqual(len(gate.validate(doc("not_affected"), NOW)), 2)
        ok = doc("not_affected", justification="vulnerable_code_not_present", impact_statement="why")
        self.assertEqual(gate.validate(ok, NOW), [])

    def test_affected_needs_action(self):
        self.assertTrue(gate.validate(doc("affected"), NOW))


if __name__ == "__main__":
    unittest.main()
