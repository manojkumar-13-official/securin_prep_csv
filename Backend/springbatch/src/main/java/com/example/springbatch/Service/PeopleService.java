package com.example.springbatch.Service;

import com.example.springbatch.Model.People;
import com.example.springbatch.Repository.PeopleRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PeopleService {

    @Autowired
    private PeopleRepo repo;

    public List<People> getAllPeoples(){
        return repo.findAll();
    }

    public Page<People> getPeopleByPagination(Pageable pageable){
        return repo.findAll(pageable);
    }
}
