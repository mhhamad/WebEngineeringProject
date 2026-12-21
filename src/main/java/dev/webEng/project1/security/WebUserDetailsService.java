package dev.webEng.project1.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import dev.webEng.project1.Models.User;
import dev.webEng.project1.Repositories.UserRepository;

@Service
public class WebUserDetailsService implements UserDetailsService{

    UserRepository userRepo;
    
    public WebUserDetailsService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        

       User user = userRepo.findByEmail(email.trim().toLowerCase()).orElseThrow(() -> new UsernameNotFoundException("Invalid email or password"));

        return new WebUserDetails(user);
    }

    
}
