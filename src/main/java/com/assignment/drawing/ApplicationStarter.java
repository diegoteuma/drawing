package com.assignment.drawing;

import com.assignment.drawing.cli.ConsoleApplication;

public final class ApplicationStarter {
    private ApplicationStarter() {
    }

    public static void main(String[] args) {
        new ConsoleApplication().run(System.in, System.out);
    }
}
