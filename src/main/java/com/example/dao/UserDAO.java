package com.example.dao;
import com.example.entity.User;
import java.util.List;
import java.util.Optional;

public interface UserDAO {

    public Optional<Long> createUser(User user) ;
    public Optional<User> getUserById(Long id) ;
    public List<User> getAllUsers();
    public boolean updateUser(Long id, String name, String email, Integer age);
    public boolean deleteUser(Long id) ;
    public Optional<User> getUserByEmail(String email) ;
}