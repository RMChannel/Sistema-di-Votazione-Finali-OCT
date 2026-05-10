package com.oct.votazionev3.Model.Giudice;

import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class GiudiceService implements UserDetailsService {
    private final GiudiceRepository giudiceRepository;

    public GiudiceService(GiudiceRepository giudiceRepository) {
        this.giudiceRepository = giudiceRepository;
    }


    @Override
    public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        GiudiceEntity giudice = giudiceRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return new CustomUserDetails(giudice);
    }

    public Optional<GiudiceEntity> findByUsername(String username) {
        return giudiceRepository.findByUsername(username);
    }

    public List<GiudiceEntity> findAll() {
        return giudiceRepository.findAll();
    }

    public List<GiudiceEntity> findAllByCategoria(String categoria) {
        return giudiceRepository.findAllByRuoliContaining(categoria);
    }

    @Transactional
    public void save(GiudiceEntity giudice) {
        giudiceRepository.save(giudice);
    }

    @Transactional
    public void delete(GiudiceEntity giudice) {
        giudiceRepository.delete(giudice);
    }
}
