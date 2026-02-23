package com.example.springbatch.Controller;

import com.example.springbatch.Model.People;
import com.example.springbatch.Service.PeopleService;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/people")
public class PeopleController {

    @Autowired
    private JobOperator jobOperator;

    @Autowired
    private Job job;

    @Autowired
    private PeopleService service;

    @PostMapping("/upload")
    public String uploadFile(){
        final JobParameters jobParameters = new JobParametersBuilder()
                .addLong("startAt",System.currentTimeMillis())
                .toJobParameters();

        try{
            final JobExecution jobExecution = jobOperator.start(job,jobParameters);
            return jobExecution.getStatus().toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "Job Failed with Exception: "+e.getMessage();
        }
    }

    @GetMapping("/entireData")
    public ResponseEntity<List<People>> getAllPeoples(){
        List<People> list = service.getAllPeoples();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/page")
    public ResponseEntity<Page<People>> getPeopleByPagination(@RequestParam("page") int page, @RequestParam("size") int size){
        Pageable pageable = PageRequest.of(page,size);
        Page<People> p = service.getPeopleByPagination(pageable);
        return ResponseEntity.ok(p);
    }
}
