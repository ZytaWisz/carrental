package com.example.carrental;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/**
 * Verifies the modular structure of the application.
 * Spring Modulith will check:
 * - Module boundaries are respected
 * - Dependencies between modules are valid
 * - No cyclic dependencies
 */
class ModularityTest {

    @Test
    void createApplicationModuleModel() {
        ApplicationModules modules = ApplicationModules.of(CarrentalApplication.class);
        modules.forEach(System.out::println);
    }

    @Test
    void verifiesModularStructure() {
        ApplicationModules modules = ApplicationModules.of(CarrentalApplication.class);
        modules.verify();
    }

    @Test
    void createModuleDocumentation() throws Exception {
        ApplicationModules modules = ApplicationModules.of(CarrentalApplication.class);
        new Documenter(modules)
                .writeDocumentation()
                .writeIndividualModulesAsPlantUml();
    }
}
