package com.example.onlinestore.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import jakarta.persistence.Table;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

import java.util.Collections;

@Entity
@Table(name = "users")

public class User  implements UserDetails{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    private String password;

    private String role;

    public User(){

    }
    public User(String username, String password, String role){
        this.username = username;
        this.password = password;
        this.role = role;

    }
    public Long getId(){
        return id;
    }
    @Override
    public String getPassword() {
        return password;
    }

    public String getRole(){
        return role;
    }
    @Override
    public String getUsername(){
        return username;
    }
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities(){
        return List.of(
                () -> "ROLE_" + role );

    }
    @Override
    public boolean isAccountNonExpired(){
        return true;
    }

    @Override
    public boolean isAccountNonLocked(){
        return true;
    }
    @Override
    public boolean isCredentialsNonExpired(){
        return true;
    }
    @Override
    public boolean isEnabled(){
        return true;
    }
}
