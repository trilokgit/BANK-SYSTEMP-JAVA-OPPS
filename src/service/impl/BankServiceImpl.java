package service.impl;

import domain.Account;
import domain.Transaction;
import domain.Type;
import repository.AccountRepository;
import repository.TransactionRepository;
import service.BankService;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class BankServiceImpl implements BankService {

    private final AccountRepository accountRepository = new AccountRepository();
    private final TransactionRepository transactionRepository = new TransactionRepository();

    @Override
    public String openAccount(String name, String email, String accountType) {

        String customerId = UUID.randomUUID().toString();
        String accountNumber = getAccountNumber();
        Account account = new Account(accountNumber,customerId,(double) 0 ,accountType);
        accountRepository.save(account);
        return accountNumber;
    }

    @Override
    public List<Account> listAccounts() {
        return accountRepository.findAll().stream()
                .sorted(Comparator.comparing(Account::getAccountNumber))
                .collect(Collectors.toList());
    }

    @Override
    public void deposit(String accountNumber, Double amount, String note) {
        Account account  = accountRepository.findByNumber(accountNumber).orElseThrow(()->new RuntimeException("Account Not Found : " + accountNumber));
        account.setBalance(account.getBalance() + amount);
        Transaction transaction = new Transaction(account.getAccountNumber(), amount ,UUID.randomUUID().toString(), note, LocalDateTime.now(), Type.DEPOSIT);
        transactionRepository.add(transaction);
    }

    @Override
    public void withdraw(String accountNumber, Double amount, String note) {
        Account account  = accountRepository.findByNumber(accountNumber).orElseThrow(()->new RuntimeException("Account Not Found : " + accountNumber));
        if(account.getBalance()<amount){
            throw new RuntimeException("INSUFFICIENT AMOUNT IN ACCOUNT : " + accountNumber);
        }
        account.setBalance(account.getBalance() - amount);
        Transaction transaction = new Transaction(account.getAccountNumber(), amount ,UUID.randomUUID().toString(), note, LocalDateTime.now(), Type.WITHDRAW);
        transactionRepository.add(transaction);
    }

    @Override
    public void transfer(String fromAccount, String toAccount, Double amount, String note) {
        Account accountFrom = accountRepository.findByNumber(fromAccount).orElseThrow(()->new RuntimeException("Account Not Found : " + fromAccount));
        Account accountTo = accountRepository.findByNumber(toAccount).orElseThrow(()->new RuntimeException("Account Not Found : " + toAccount));
        if(accountFrom.getBalance() < amount) {
            throw new RuntimeException("INSUFFICIENT AMOUNT IN ACCOUNT : " + fromAccount);
        }
        accountFrom.setBalance(accountFrom.getBalance()-amount);
        accountTo.setBalance(accountTo.getBalance()+amount);
        Transaction transaction1 = new Transaction(accountFrom.getAccountNumber(),amount,UUID.randomUUID().toString(),note,LocalDateTime.now(),Type.TRANSFER_OUT);
        Transaction transaction2 = new Transaction(accountTo.getAccountNumber(),amount,UUID.randomUUID().toString(),note,LocalDateTime.now(),Type.TRANSFER_IN);
        transactionRepository.add(transaction1);
        transactionRepository.add(transaction2);


    }

    @Override
    public List<Transaction> statement() {
        return transactionRepository.findAll().stream()
                .sorted(Comparator.comparing(Transaction::getTimestamp))
                .collect(Collectors.toList());
    }

    @Override
    public Account searchAccount(String accountNumber) {
        return accountRepository.findByNumber(accountNumber).orElseThrow(()->new RuntimeException("Account Not Found : " + accountNumber));
    }

    public String getAccountNumber(){
        int size = accountRepository.findAll().size()+1;
        return String.format("AC%06d",size);
    }
}
