package devos.food_menu.architecture;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

import devos.food_menu.orders.infrastructure.adapter.out.menu.FoodCatalogAdapter;

class ArchitectureRulesTest {

    private static final String ROOT = "devos.food_menu.";
    private static final String MENU = ROOT + "menu..";
    private static final String ORDERS = ROOT + "orders..";

    private static final JavaClasses PRODUCTION_CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("devos.food_menu");

    @ParameterizedTest
    @ValueSource(strings = {"menu", "orders"})
    void domainIsPlainJava(String context) {
        classes().that().resideInAPackage(ROOT + context + ".domain..")
                .should().onlyDependOnClassesThat().resideInAnyPackage("java..", ROOT + context + ".domain..")
                .check(PRODUCTION_CLASSES);
    }

    /** Spring is only tolerated for @Service and @Transactional, and Lombok for generated constructors. */
    @ParameterizedTest
    @ValueSource(strings = {"menu", "orders"})
    void applicationOnlyKnowsItsDomainAndItsPorts(String context) {
        classes().that().resideInAPackage(ROOT + context + ".application..")
                .should().onlyDependOnClassesThat().resideInAnyPackage(
                        "java..",
                        "lombok",
                        "org.springframework.stereotype..",
                        "org.springframework.transaction.annotation..",
                        ROOT + context + ".domain..",
                        ROOT + context + ".application..",
                        ROOT + "shared.application..")
                .check(PRODUCTION_CLASSES);
    }

    @Test
    void ordersReachesMenuOnlyThroughItsAntiCorruptionLayer() {
        noClasses().that(resideInAPackage(ORDERS)).and().doNotBelongToAnyOf(FoodCatalogAdapter.class)
                .should().dependOnClassesThat().resideInAPackage(MENU)
                .check(PRODUCTION_CLASSES);
    }

    @Test
    void antiCorruptionLayerUsesMenuUseCasesAndNotItsInternals() {
        noClasses().that().belongToAnyOf(FoodCatalogAdapter.class)
                .should().dependOnClassesThat().resideInAnyPackage(
                        ROOT + "menu.application.port.out..",
                        ROOT + "menu.application.usecase..",
                        ROOT + "menu.infrastructure..")
                .check(PRODUCTION_CLASSES);
    }

    @Test
    void menuDoesNotKnowOrders() {
        noClasses().that().resideInAPackage(MENU)
                .should().dependOnClassesThat().resideInAPackage(ORDERS)
                .check(PRODUCTION_CLASSES);
    }
}
