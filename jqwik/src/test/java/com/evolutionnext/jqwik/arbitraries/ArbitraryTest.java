package com.evolutionnext.jqwik.arbitraries;

import com.evolutionnext.jqwik.models.Student;
import com.evolutionnext.jqwik.models.StudentId;
import net.jqwik.api.*;
import net.jqwik.api.arbitraries.IntegerArbitrary;

import java.util.List;

public class ArbitraryTest {

    public Arbitrary<StudentId> createStudentId() {
        IntegerArbitrary integers = Arbitraries.integers().between(0, 999);
        return integers.flatMap(first ->
            integers.map(last ->
                String.format("%04d-%04d", first, last))).map(StudentId::new);
    }

    @Provide
    public Arbitrary<Student> createStudent() {
        return createStudentId().flatMap(studentId ->
            Arbitraries.strings().alpha().flatMap(firstName ->
                Arbitraries.strings().alpha().map(lastName -> new Student(0L, studentId, firstName, lastName))
            )
        );
    }

    @Property(tries = 3, seed = "-1325291277570831991")
    public void createStudentProperty(@ForAll("createStudent") Student student) {
        System.out.printf("Student: %s%n", student);
    }

    public Arbitrary<Student> createStudentNamed(String name) {
        return createStudent().map(s -> new Student(s.id(), s.studentId(), name, s.lastName()));
    }

    @Provide
    public Arbitrary<Student> createStudentsWithPercentageNamedSteve() {
        return Arbitraries.integers().between(1, 100)
            .flatMap(number -> Arbitraries.frequencyOf(
            Tuple.of(number, createStudentNamed("Steve")),
            Tuple.of(100 - number, createStudent())
        ));
    }

    @Property
    public void testListOfProvide(@ForAll List<@From("createStudentsWithPercentageNamedSteve") Student> students) {
        long count = students.stream().filter(s -> s.firstName().equals("Steve")).count();
        System.out.printf("Total List: %d\tSteve List: %d%n", students.size(), count);
    }


    @Provide()
    public Arbitrary<Student> createStudentPoorly() {
        // BAD: Sampling values outside of the Arbitrary pipeline,
        // I can really only create one because I got a sample

        StudentId studentId = createStudentId().sample();
        String firstName = Arbitraries.strings().alpha().sample();
        String lastName = Arbitraries.strings().alpha().sample();

        // Wrapping constant values in a "constant" Arbitrary
        return Arbitraries.just(new Student(0L, studentId, firstName, lastName));
    }


    /**
     * By using `sample()` in createStudentPoorly(), we break the functional nature of property testing
     * and the seed value is not respected since sampling happens outside the Arbitrary pipeline
     */
    @Property(seed="-2699408261846660881")
    public void testStudentPoorly(@ForAll("createStudentPoorly") Student student) {
        System.out.printf("Student: %s%n", student);
    }
}
