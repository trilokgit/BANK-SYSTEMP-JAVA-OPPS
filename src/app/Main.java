package app;

import domain.Account;
import domain.Type;
import service.BankService;
import service.impl.BankServiceImpl;

import java.util.Scanner;

public class Main {

    static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BankService bankService = new BankServiceImpl();
        System.out.println("Welcome to Console Bank");
        boolean running = true;
        while (running){
        System.out.println("""
                
                --------------------------------------------
                1) Open Account
                2) Deposit
                3) Withdraw
                4) Transfer
                5) Account Statements
                6) List Account
                7) Search Accounts by Customer Name
                0) Exit
                ---------------------------------------------
                
                """);
        System.out.println("CHOOSE: ");
        String choice = scanner.nextLine().trim();
        System.out.println("CHOICE: " + choice);

        switch (choice){
            case "1"-> openAccount(scanner,bankService);
            case "2"-> deposit(scanner,bankService);
            case "3"-> withdraw(scanner,bankService);
            case "4"-> transfer(scanner,bankService);
            case "5"-> statement(scanner,bankService);
            case "6"-> listAccounts(scanner,bankService);
            case "7"-> searchAccounts(scanner,bankService);
            case "0"-> running=false;
            default -> System.out.println("INVALID OPTION ENTERED, PLEASE TRY VALID OPTION");
        }
        }
    }

    private static void openAccount(Scanner scanner,BankService bankService) {
        System.out.println("Customer name: ");
        String name = scanner.nextLine().trim();
        System.out.println("Customer email: ");
        String email = scanner.nextLine().trim();
        System.out.println("Account Type (SAVING/CURRENT): ");
        String accountType = scanner.nextLine().trim();
        System.out.println("Initial Deposit (optional): ");
        String amount = scanner.nextLine().trim();
        Double initial = Double.valueOf(amount);
        String accountNumber = bankService.openAccount(name,email,accountType);
        if(initial >0){
            bankService.deposit(accountNumber, initial,"INITIAL DEPOSIT");
        }
        System.out.println("Account Created Successfully with Account Number : " + accountNumber);


    }

    private static void deposit(Scanner scanner,BankService bankService) {
        System.out.println("Account Number : ");
        String accountNumber = scanner.nextLine().trim();
        System.out.println("Amount : ");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.deposit(accountNumber,amount,"DEPOSIT");
        System.out.println("AMOUNT " + amount + " DEPOSITED SUCCESSFULLY IN YOUR ACCOUNT!" + accountNumber);
    }

    private static void withdraw(Scanner scanner,BankService bankService) {
        System.out.println("Account Number : ");
        String accountNumber = scanner.nextLine().trim();
        System.out.println("Amount : ");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.withdraw(accountNumber,amount,"WITHDRAW");
        System.out.println("AMOUNT " + amount + " WITHDRAW SUCCESSFULLY IN YOUR ACCOUNT!" + accountNumber);
    }

    private static void transfer(Scanner scanner, BankService bankService) {
        System.out.println("From Account : ");
        String fromAccount = scanner.nextLine().trim();
        System.out.println("To Account : ");
        String toAccount = scanner.nextLine().trim();
        System.out.println("Amount Want To Transfer : ");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.transfer(fromAccount,toAccount,amount, "TRANSFER");
        System.out.println("Amount Transfer from account " + fromAccount + " To Account " + toAccount + "Of Amount " + amount);

    }

    private static void statement(Scanner scanner,BankService bankService) {
        bankService.statement().forEach(t->{
            System.out.println(" --> " + t.getAccountNumber() + " | " + t.getId() + " | " + t.getAmount() + " | " + t.getTimestamp() + " | " + t.getType() + " | " + t.getNote());
        });

    }

    private static void listAccounts(Scanner scanner,BankService bankService) {
        System.out.println("TOTAL ACCOUNT FOUND : " + bankService.listAccounts().toArray().length);
        if(bankService.listAccounts().toArray().length==0){
            System.out.println("NO ACCOUNT FOUND");
            return;
        }
        System.out.println("ACCOUNT NUMBER | ACCOUNT TYPE | BALANCE");
        bankService.listAccounts().forEach(a->{
            System.out.println("--> " + a.getAccountNumber() + " | " + a.getAccountType() + " | " + a.getBalance());
        });
    }

    private static void searchAccounts(Scanner scanner,BankService bankService) {
        System.out.println("Enter Account Details : ");
        String accountNumber = scanner.nextLine().trim();
        Account account = bankService.searchAccount(accountNumber);
        System.out.println("Account Number : " + account.getAccountNumber());
        System.out.println("Account Type : " + account.getAccountType());
        System.out.println("Account Balance : " + account.getBalance());
        System.out.println("Account CustomerId : " + account.getCustomerId());

    }

}
