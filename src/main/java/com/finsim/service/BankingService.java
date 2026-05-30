package com.finsim.service;

import com.finsim.model.Transaction;
import com.finsim.model.User;
import com.finsim.repository.TransactionRepository;
import com.finsim.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BankingService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public BankingService(UserRepository userRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    public Optional<User> findUser(String username) {
        return userRepository.findById(username);
    }

    public Optional<User> authenticate(String username, String password) {
        return userRepository.findById(username)
                .filter(user -> user.getPassword().equals(password));
    }

    @Transactional
    public User register(User user) {
        if (userRepository.existsById(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        return userRepository.save(user);
    }

    @Transactional
    public void deposit(String username, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        User user = requireUser(username);
        double newBalance = user.getBalance() + amount;
        user.setBalance(newBalance);
        userRepository.save(user);
        transactionRepository.save(new Transaction(username, "Deposited", amount, newBalance));
    }

    @Transactional
    public void withdraw(String username, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        User user = requireUser(username);
        if (amount > user.getBalance()) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        if (amount > user.getWlimit()) {
            throw new IllegalArgumentException("Withdrawal limit exceeded");
        }
        double newBalance = user.getBalance() - amount;
        user.setBalance(newBalance);
        userRepository.save(user);
        transactionRepository.save(new Transaction(username, "Withdraw", -amount, newBalance));
    }

    @Transactional
    public void transfer(String sender, String receiverUsername, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (sender.equals(receiverUsername)) {
            throw new IllegalArgumentException("Cannot transfer to yourself");
        }
        User senderUser = requireUser(sender);
        User receiverUser = requireUser(receiverUsername);

        if (amount > senderUser.getBalance()) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        double senderBalance = senderUser.getBalance() - amount;
        double receiverBalance = receiverUser.getBalance() + amount;

        senderUser.setBalance(senderBalance);
        receiverUser.setBalance(receiverBalance);
        userRepository.save(senderUser);
        userRepository.save(receiverUser);

        transactionRepository.save(new Transaction(sender, "Transferred to " + receiverUsername, -amount, senderBalance));
        transactionRepository.save(new Transaction(receiverUsername, "Transferred from " + sender, amount, receiverBalance));
    }

    @Transactional
    public void updateProfile(String username, String field, String value) {
        User user = requireUser(username);
        switch (field) {
            case "password" -> user.setPassword(value);
            case "phone" -> user.setPhone(value);
            case "email" -> user.setEmail(value);
            default -> throw new IllegalArgumentException("Invalid field");
        }
        userRepository.save(user);
    }

    public List<Transaction> getPassbook(String username) {
        return transactionRepository.findByUsernameOrderByCreatedAtDesc(username);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> filterUsersByBalance(Double minBalance, Double maxBalance) {
        double min = minBalance != null ? minBalance : 0.0;
        double max = maxBalance != null ? maxBalance : Double.MAX_VALUE;
        return userRepository.findByBalanceBetween(min, max);
    }

    private User requireUser(String username) {
        return userRepository.findById(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
