package com.cognifyz.lab.task01;

import java.util.List;

/**
 * Original bank of 12 computer science and Java programming questions.
 */
public final class QuizQuestionBank {
    private QuizQuestionBank() {
    }

    /**
     * Returns an unmodifiable list of quiz questions covering Java, OOP, data structures,
     * algorithms, and version control fundamentals.
     */
    public static List<QuizQuestion> defaultQuestions() {
        return List.of(
                new QuizQuestion(
                        "What is the time complexity of binary search on a sorted array of n elements?",
                        List.of("O(1)", "O(log n)", "O(n)", "O(n log n)"),
                        1,
                        "Binary search halves the remaining search interval on every comparison."
                ),
                new QuizQuestion(
                        "In Java, which keyword prevents a class from being subclassed?",
                        List.of("static", "abstract", "final", "private"),
                        2,
                        "Declaring a class final prevents inheritance."
                ),
                new QuizQuestion(
                        "Which Java collection guarantees unique elements without preserving insertion order by default?",
                        List.of("ArrayList", "HashSet", "LinkedList", "ArrayDeque"),
                        1,
                        "HashSet uses hashing to enforce uniqueness and makes no ordering guarantee."
                ),
                new QuizQuestion(
                        "Which data structure follows the First-In, First-Out (FIFO) principle?",
                        List.of("Stack", "Queue", "Binary Heap", "Tree"),
                        1,
                        "In a queue, the element inserted earliest is removed first."
                ),
                new QuizQuestion(
                        "What does the HTTP status code 404 signify?",
                        List.of(
                                "Server crashed unexpectedly",
                                "Authentication required",
                                "Resource not found",
                                "Request redirected permanently"
                        ),
                        2,
                        "404 Not Found means the server could not locate the requested resource."
                ),
                new QuizQuestion(
                        "In Java, which method must be implemented to define a class's natural ordering?",
                        List.of("equals(Object)", "hashCode()", "compareTo(T)", "toString()"),
                        2,
                        "Implementing Comparable<T> requires compareTo(T) to specify natural order."
                ),
                new QuizQuestion(
                        "What is the primary purpose of encapsulation in Object-Oriented Programming?",
                        List.of(
                                "Running code in parallel threads",
                                "Hiding internal state and exposing controlled operations",
                                "Duplicating superclass logic across subclasses",
                                "Avoiding all method calls"
                        ),
                        1,
                        "Encapsulation protects invariants by keeping fields private behind validated methods."
                ),
                new QuizQuestion(
                        "Which Git command creates a new branch and switches to it in modern Git?",
                        List.of("git switch -c feature", "git clone feature", "git init feature", "git reset --hard feature"),
                        0,
                        "git switch -c <branch> creates the branch and moves HEAD onto it."
                ),
                new QuizQuestion(
                        "In Java, how are String objects characterized?",
                        List.of("Mutable byte arrays", "Immutable character sequences", "Primitive value types", "Thread-unsafe builders"),
                        1,
                        "Java String instances cannot be modified after creation; operations return new Strings."
                ),
                new QuizQuestion(
                        "Which exception is thrown when dividing an int by zero in Java?",
                        List.of("NullPointerException", "ArithmeticException", "NumberFormatException", "IllegalStateException"),
                        1,
                        "Integer division by zero throws ArithmeticException, unlike floating-point division which yields Infinity or NaN."
                ),
                new QuizQuestion(
                        "Which Java statement automatically closes resources that implement AutoCloseable?",
                        List.of("synchronized block", "try-with-resources", "switch expression", "static initializer"),
                        1,
                        "try-with-resources guarantees close() is called even when an exception occurs."
                ),
                new QuizQuestion(
                        "When comparing two Java String objects for identical characters, which approach is correct?",
                        List.of("Using == operator", "Using .equals()", "Using .hashCode() alone", "Using != operator"),
                        1,
                        "== compares object references, whereas .equals() compares string content."
                )
        );
    }
}
