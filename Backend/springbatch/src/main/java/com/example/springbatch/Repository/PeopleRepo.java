package com.example.springbatch.Repository;

import com.example.springbatch.Model.People;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PeopleRepo extends JpaRepository<People,Long> {
}
