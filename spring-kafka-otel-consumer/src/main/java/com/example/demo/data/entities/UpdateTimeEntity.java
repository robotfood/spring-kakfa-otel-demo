package com.example.demo.data.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.Id; 
import jakarta.persistence.Table;
import java.time.Instant; 

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "updates")
public class UpdateTimeEntity {

	@Id
	private String topic;

    private Instant timestamp; // <-- Change type to Instant
}
