package dev.webEng.project1.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import dev.webEng.project1.Models.User;
// adapter between UserDetails(what spring security understand) and out model.user
public class WebUserDetails implements UserDetails{
    User user;


    public WebUserDetails(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public String getPassword() {
        return user.getPasswordHash();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_"+user.getRole().name()));
    }


    @Override
    public boolean isEnabled() {
        return !user.isBlocked();
    }
    
    
}
