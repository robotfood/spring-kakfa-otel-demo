package com.example.demo.repository;

import org.springframework.data.repository.CrudRepository;
import com.example.demo.data.entities.UpdateTimeEntity;

// The entity is UpdateTimeEntity, and the ID type is String (the topic)
public interface UpdateTimeRepository extends CrudRepository<UpdateTimeEntity, String> {
	// No custom methods needed for the basic upsert via save()
}
