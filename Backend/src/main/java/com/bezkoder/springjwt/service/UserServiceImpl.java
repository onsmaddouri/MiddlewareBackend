package com.bezkoder.springjwt.service;

import com.bezkoder.springjwt.models.User;
import com.bezkoder.springjwt.models.Role;
import com.bezkoder.springjwt.models.ERole;
import com.bezkoder.springjwt.repository.UserRepository;
import com.bezkoder.springjwt.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RoleRepository roleRepository;

    @Override
    public User saveUser(User user) {
        // Convertir les rôles si nécessaire
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            Set<Role> convertedRoles = new HashSet<>();
            for (Role role : user.getRoles()) {
                if (role.getName() != null) {
                    // Trouver le rôle existant dans la base de données
                    Role existingRole = roleRepository.findByName(role.getName()).orElse(null);
                    if (existingRole == null) {
                        // Créer le rôle s'il n'existe pas
                        existingRole = new Role(role.getName());
                        existingRole = roleRepository.save(existingRole);
                    }
                    convertedRoles.add(existingRole);
                }
            }
            user.setRoles(convertedRoles);
        } else {
            // Si aucun rôle n'est spécifié, assigner ROLE_USER par défaut
            Role defaultRole = roleRepository.findByName(ERole.ROLE_USER).orElse(null);
            if (defaultRole == null) {
                defaultRole = new Role(ERole.ROLE_USER);
                defaultRole = roleRepository.save(defaultRole);
            }
            user.setRoles(Set.of(defaultRole));
        }
        return userRepository.save(user);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public User updateUser(Long id, User user) {
        User existingUser = userRepository.findById(id).orElse(null);
        if (existingUser != null) {
            existingUser.setUsername(user.getUsername());
            existingUser.setEmail(user.getEmail());
            
            // Convertir les rôles si nécessaire
            if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                Set<Role> convertedRoles = new HashSet<>();
                for (Role role : user.getRoles()) {
                    if (role.getName() != null) {
                        // Trouver le rôle existant dans la base de données
                        Role existingRole = roleRepository.findByName(role.getName()).orElse(null);
                        if (existingRole == null) {
                            // Créer le rôle s'il n'existe pas
                            existingRole = new Role(role.getName());
                            existingRole = roleRepository.save(existingRole);
                        }
                        convertedRoles.add(existingRole);
                    }
                }
                existingUser.setRoles(convertedRoles);
            } else {
                // Si aucun rôle n'est spécifié, garder le rôle actuel ou assigner ROLE_USER par défaut
                if (existingUser.getRoles() == null || existingUser.getRoles().isEmpty()) {
                    Role defaultRole = roleRepository.findByName(ERole.ROLE_USER).orElse(null);
                    if (defaultRole == null) {
                        defaultRole = new Role(ERole.ROLE_USER);
                        defaultRole = roleRepository.save(defaultRole);
                    }
                    existingUser.setRoles(Set.of(defaultRole));
                }
            }
            
            return userRepository.save(existingUser);
        }
        return null;
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public long countAllUsers() {
        return userRepository.count();

    }
}
