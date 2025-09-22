package com.evolutionnext.jqwik.arbitraries;

import com.evolutionnext.testcontainers.models.Student;
import com.evolutionnext.testcontainers.models.StudentId;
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

    public Arbitrary<Student> createStudent() {
        return createStudentId().flatMap(studentId ->
            Arbitraries.strings().alpha().flatMap(firstName ->
                Arbitraries.strings().alpha().map(lastName -> new Student(0L, studentId, firstName, lastName))
            )
        );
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
}
