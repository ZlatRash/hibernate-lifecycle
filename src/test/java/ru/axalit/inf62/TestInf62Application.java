package ru.axalit.inf62;

import org.springframework.boot.SpringApplication;

public class TestInf62Application {

    public static void main(String[] args) {
        SpringApplication.from(Inf62Application::main).with(TestcontainersConfiguration.class).run(args);
    }

}
