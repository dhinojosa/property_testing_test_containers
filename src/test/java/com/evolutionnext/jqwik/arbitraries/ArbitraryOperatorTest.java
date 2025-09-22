package com.evolutionnext.jqwik.arbitraries;


import com.github.javafaker.Faker;
import net.jqwik.api.*;

public class ArbitraryOperatorTest {

    @Provide("justHelloWorld")
    Arbitrary<String> justHelloWorld() {
        return Arbitraries.just("Hello World");
    }

    @Property
    void justProperty(@ForAll("justHelloWorld") String helloWorld) {
        System.out.println(helloWorld);
    }

    public record Employee(Integer employeeId, String firstName, String lastName) {
    }

    @Provide
    Arbitrary<Employee> employeeArbitraryRaw() {
        return Combinators
            .combine(Arbitraries.integers(),
                Arbitraries.strings(),
                Arbitraries.strings())
            .as(Employee::new);
    }

    @Provide
    Arbitrary<Employee> employeeArbitraryPositiveId() {
        return Combinators
            .combine(Arbitraries.integers().greaterOrEqual(0),
                Arbitraries.strings(),
                Arbitraries.strings())
            .as(Employee::new);
    }

    @Provide
    Arbitrary<Employee> employeeArbitraryPositiveIdAndAlphaNames() {
        return Combinators
            .combine(Arbitraries.integers().greaterOrEqual(0),
                Arbitraries.strings().alpha(),
                Arbitraries.strings().alpha())
            .as(Employee::new);
    }

    @Provide
    Arbitrary<Employee> employeeArbitraryPositiveIdAndFakerNames() {
        Faker faker = new Faker();
        return Combinators.combine(
            Arbitraries.integers().greaterOrEqual(0),
            Arbitraries.create(() -> faker.name().firstName()),
            Arbitraries.create(() -> faker.name().lastName())
        ).as(Employee::new);
    }

    @Property
    public void testEmployeeArbitraryRaw(@ForAll("employeeArbitraryRaw") Employee employee) {
        System.out.printf("Employee: %s%n", employee);
    }

    @Property
    public void testEmployeeArbitraryPositiveId(@ForAll("employeeArbitraryPositiveId") Employee employee) {
        System.out.printf("Employee: %s%n", employee);
    }

    @Property
    public void testEmployeeArbitraryPositiveIdAndAlphaNames(@ForAll("employeeArbitraryPositiveIdAndAlphaNames") Employee employee) {
        System.out.printf("Employee: %s%n", employee);
    }

    @Property
    public void testEmployeeArbitraryPositiveIdAndFakerNames(@ForAll("employeeArbitraryPositiveIdAndFakerNames") Employee employee) {
        System.out.printf("Employee: %s%n", employee);
    }

    public record StoreEmployee(Integer employeeId, String firstName, String lastName, Department department,
                                Title title) {
    }

    public record Department(String name) {
    }

    public record Title(String title) {
    }

    Arbitrary<Department> departmentArbitrary() {
        return Arbitraries.of("Appliances", "Accounting").map(Department::new);
    }

    Arbitrary<Title> appliancesTitleArbitrary() {
        return Arbitraries.of("Mechanic", "Service", "Installation").map(Title::new);
    }

    Arbitrary<Title> accountingTitleArbitrary() {
        return Arbitraries.of("Auditing", "Receivable", "Payable", "Payroll").map(Title::new);
    }


    Arbitrary<Title> fromDepartment(Department department) {
        return department.name().equals("Appliances") ? appliancesTitleArbitrary() : accountingTitleArbitrary();
    }

    Arbitrary<Tuple.Tuple2<Department, Title>> departmentTitleArbitrary() {
        return departmentArbitrary()
            .flatMap(department -> fromDepartment(department)
                .map(title -> Tuple.of(department, title)));
    }

    @Provide
    Arbitrary<StoreEmployee> storeEmployeeArbitrary() {
        return departmentTitleArbitrary().flatMap(t2 ->
            Combinators.combine(
                Arbitraries.integers().greaterOrEqual(0),
                Arbitraries.create(() -> new Faker().name().firstName()),
                Arbitraries.create(() -> new Faker().name().lastName())
            ).as((id, firstName, lastName) ->
                new StoreEmployee(id, firstName, lastName, t2.get1(), t2.get2())
            )
        );
    }

    @Property(tries = 20)
    void testDepartmentRoleArbitrary(@ForAll("storeEmployeeArbitrary") StoreEmployee storeEmployee) {
        System.out.printf("Store Employee: %s%n", storeEmployee);
    }
}
