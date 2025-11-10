// LIBRARIES USED

import java.util.ArrayList;   //  Used to store multiple Bill objects in a dynamic list
import java.util.Scanner;     //  Used to take user input from the console
import java.io.FileWriter;    //  Used to write bill data to a file
import java.io.IOException;   //  Used to handle file writing errors with try-catch

//  MAIN CLASS
public class ElectricityBillSystem {

    //  Global list to store all bills generated
    static ArrayList<Bill> bills = new ArrayList<>();
    
    //  CONSUMER CLASS
    //  Stores consumer information: ID, Name, and Units Consumed
    static class Consumer {
        private String id;
        private String name;
        private int unitsConsumed;

        // Constructor
        public Consumer(String id, String name, int units) {
            this.id = id;
            this.name = name;
            this.unitsConsumed = units;
        }

        // Getters used to read the value of private fields from outside the class
        public String getId() { return id; }
        public String getName() { return name; }
        public int getUnitsConsumed() { return unitsConsumed; }
    }

    //  BILL CLASS
    //  Calculates total bill and stores billing details
    static class Bill {
        private Consumer consumer;
        private double totalAmount;

        // Constructor: calculate bill when object is created
        public Bill(Consumer consumer) {
            this.consumer = consumer;
            this.totalAmount = calculateBill(consumer.getUnitsConsumed());
        }

        //  Bill calculation logic with slab-based charges + fixed meter charge
        private double calculateBill(int units) {
            double amount = 0;

            if (units <= 100) {
                amount = units * 1.5;
            } else if (units <= 300) {
                amount = (100 * 1.5) + (units - 100) * 2.5;
            } else if (units <= 500) {
                amount = (100 * 1.5) + (200 * 2.5) + (units - 300) * 4.0;
            } else {
                amount = (100 * 1.5) + (200 * 2.5) + (200 * 4.0) + (units - 500) * 6.0;
            }

            return amount + 50; // ✅ Fixed ₹50 meter charge
        }

        //  Print bill details to console
        public void printBill() {
            System.out.println("\n----- Electricity Bill -----");
            System.out.println("Consumer ID   : " + consumer.getId());
            System.out.println("Consumer Name : " + consumer.getName());
            System.out.println("Units Consumed: " + consumer.getUnitsConsumed());
            System.out.println("Total Amount  : Rs. " + String.format("%.2f", totalAmount));
            System.out.println("----------------------------");
        }

        //  Format bill for saving to file
        public String toFileString() {
            return consumer.getId() + "," + consumer.getName() + "," +
                   consumer.getUnitsConsumed() + "," + String.format("%.2f", totalAmount);
        }
    }

    //  THREAD CLASS
    // Thread class is used in Java to run tasks in parallel or asynchronously 
    // meaning things can happen at the same time without blocking the rest of the program.


    //  Allows bill calculation to run in parallel using Runnable interface
    static class BillCalculatorThread implements Runnable {
        private Consumer consumer;

        // Constructor: takes a consumer to work on
        public BillCalculatorThread(Consumer consumer) {
            this.consumer = consumer;
        }

        //  Code to run when thread starts
        @Override
        // overriding a method from a parent class 
        public void run() {
            Bill b = new Bill(consumer); // create a bill

            //  Thread-safe way to add bill to shared list
            synchronized (bills) {
                bills.add(b);
            }

            b.printBill(); // print the bill
        }
    }

    // MAIN METHOD: Program starts here
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in); //  Used to take input from user
        int choice; // user menu choice

        do {
            //  Menu
            System.out.println("\n==== Electricity Billing System (with Threads) ====");
            System.out.println("1. Add New Bill (Threaded)");
            System.out.println("2. View All Bills");
            System.out.println("3. Save Bills to File");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine(); // clear newline

            switch (choice) {
                case 1:
                    //  Input consumer details
                    System.out.print("Enter Consumer ID: ");
                    String id = sc.nextLine();

                    System.out.print("Enter Consumer Name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter Units Consumed: ");
                    int units = sc.nextInt();
                    sc.nextLine();

                    Consumer c = new Consumer(id, name, units); // create consumer

                    //  Create and start a thread to calculate bill
                    Thread t = new Thread(new BillCalculatorThread(c));
                    t.start();

                    //  Optional: wait for thread to finish
                    try {
                        t.join();
                    } catch (InterruptedException e) {
                        System.out.println("Thread interrupted: " + e.getMessage());
                    }

                    break;

                case 2:
                    //  Display all stored bills
                    if (bills.isEmpty()) {
                        System.out.println("No bills available.");
                    } else {
                        for (Bill bill : bills) {
                            bill.printBill();
                        }
                    }
                    break;

                case 3:
                    //  Save all bills to a file (bills.txt)
                    try (FileWriter fw = new FileWriter("bills.txt", true)) {
                        for (Bill bill : bills) {
                            fw.write(bill.toFileString() + "\n");
                        }
                        System.out.println("Bills saved to bills.txt");
                    } catch (IOException e) {
                        //  Handle file writing errors
                        System.out.println("Error saving file: " + e.getMessage());
                    }
                    break;

                case 4:
                    System.out.println("Exiting... Thank you!");
                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }

        } while (choice != 4);

        sc.close(); //  Close the scanner to avoid memory leaks
    }
}
