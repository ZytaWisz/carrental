package com.example.carrental;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger log = LoggerFactory.getLogger(ModularityTest.class);

    @Test
    @Tag("documentation")
    void createApplicationModuleModel() {
        ApplicationModules modules = ApplicationModules.of(CarRentalApplication.class);
        modules.forEach(module -> log.info("{}", module));
    }

    @Test
    void verifiesModularStructure() {
        ApplicationModules modules = ApplicationModules.of(CarRentalApplication.class);

        // This will throw exception if structure is invalid
        modules.verify();
    }

    @Test
    @Tag("documentation")
    void createModuleDocumentation() throws Exception {
        ApplicationModules modules = ApplicationModules.of(CarRentalApplication.class);

        new Documenter(modules)
                .writeDocumentation()
                .writeIndividualModulesAsPlantUml();
    }
}
