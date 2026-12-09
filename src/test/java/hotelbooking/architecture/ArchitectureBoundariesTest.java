package hotelbooking.architecture;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages="hotelbooking", importOptions=ImportOption.DoNotIncludeTests.class)
class ArchitectureBoundariesTest {
    @ArchTest static final ArchRule room_module_does_not_know_other_business_modules = noClasses()
            .that().resideInAPackage("hotelbooking.rooms..")
            .should().dependOnClassesThat().resideInAnyPackage("hotelbooking.reservations..","hotelbooking.payments..","hotelbooking.notifications..","hotelbooking.saga..");
    @ArchTest static final ArchRule notification_module_uses_contracts_not_domain_objects = noClasses()
            .that().resideInAPackage("hotelbooking.notifications..")
            .should().dependOnClassesThat().resideInAnyPackage("hotelbooking.reservations..","hotelbooking.rooms..","hotelbooking.payments..");
    @ArchTest static final ArchRule payment_module_does_not_depend_on_booking_domain = noClasses()
            .that().resideInAPackage("hotelbooking.payments..")
            .should().dependOnClassesThat().resideInAnyPackage("hotelbooking.reservations..","hotelbooking.rooms..");
}
