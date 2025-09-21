package com.example.util;

import java.util.Scanner;

public class ScannerWrapperImpl implements ScannerWrapper {
    private final Scanner scanner;

    public ScannerWrapperImpl() {
        this.scanner = new Scanner(System.in);
    }

    public ScannerWrapperImpl(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public String nextLine() {
        return scanner.nextLine();
    }

    @Override
    public int nextInt() {
        return scanner.nextInt();
    }

    @Override
    public void close() {
        scanner.close();
    }
}