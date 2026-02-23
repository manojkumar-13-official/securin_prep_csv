package com.example.springbatch.Config;

import com.example.springbatch.Model.People;
import com.example.springbatch.Repository.PeopleRepo;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.data.RepositoryItemWriter;
import org.springframework.batch.infrastructure.item.data.builder.RepositoryItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.LineMapper;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.infrastructure.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfig {

    @Autowired
    private PeopleRepo peopleRepo;


    @Bean
    public FlatFileItemReader<People> reader(){
        return new FlatFileItemReaderBuilder<People>()
                .name("peopleItemReader")
                .resource(new ClassPathResource("people-1000.csv"))
                .linesToSkip(1)
                .lineMapper(lineMapper())
                .targetType(People.class)
                .build();
    }

    private LineMapper<People> lineMapper(){
        DefaultLineMapper<People> lineMapper = new DefaultLineMapper<>();

        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setDelimiter(",");
        tokenizer.setStrict(false);
        tokenizer.setNames("id","userId","firstName","lastName","gender","email","phone","dateOfBirth","jobTitle");

        BeanWrapperFieldSetMapper<People> fieldSetMapper = new BeanWrapperFieldSetMapper<>();

        fieldSetMapper.setTargetType(People.class);

        lineMapper.setLineTokenizer(tokenizer);
        lineMapper.setFieldSetMapper(fieldSetMapper);
        return lineMapper;
    }

//    @Bean
//    public RepositoryItemWriter<People> writer(PeopleRepo peopleRepo){
//        RepositoryItemWriter<People> writer = new RepositoryItemWriter<>();
//        writer.setRepository(peopleRepo);
//        writer.setMethodName("save");
//        return writer;
//    }

    @Bean
    public RepositoryItemWriter<People> writer(){
        return new RepositoryItemWriterBuilder<People>()
                .repository(peopleRepo)
                .methodName("save")
                .build();
    }

    @Bean
    public Job job(JobRepository jobRepository, Step step){
        return new JobBuilder("importPeople",jobRepository)
                .start(step)
                .build();
    }

    @Bean
    public Step step(JobRepository jobRepository, PlatformTransactionManager transactionManager){
        return new StepBuilder("csvFileImport",jobRepository)
                .<People,People>chunk(50)
                .reader(reader())
                .writer(writer())
                .transactionManager(transactionManager)
                .build();
    }
}
