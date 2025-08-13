package com.api.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",   // path to your feature files
        glue = "com.api.stepdefinitions",             // package containing step definitions
        plugin = {
                "pretty",                           // readable console output
                "html:target/cucumber-reports.html", // HTML report
                "json:target/cucumber.json"         // JSON report
        },
        monochrome = true
)
public class TestRunner extends AbstractTestNGCucumberTests {
}
