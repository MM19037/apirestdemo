package sv.edu.ues.dam235.apirestdemo.implementations;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import sv.edu.ues.dam235.apirestdemo.configs.CustomerDetailServices;
import sv.edu.ues.dam235.apirestdemo.dtos.TokenDTO;
import sv.edu.ues.dam235.apirestdemo.dtos.UserDTO;
import sv.edu.ues.dam235.apirestdemo.entities.User;
import sv.edu.ues.dam235.apirestdemo.repositories.ProductRepository;
import sv.edu.ues.dam235.apirestdemo.repositories.UserRepository;
import sv.edu.ues.dam235.apirestdemo.services.AuthServices;
import sv.edu.ues.dam235.apirestdemo.utilities.JwtUtil;

import java.util.Optional;

@Slf4j
@Service
public class AuthServicesImpl implements AuthServices {
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private CustomerDetailServices customerDetailServices;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private AuthServicesImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public TokenDTO login(String user, String pass) {
        TokenDTO token = new TokenDTO();
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(user, pass)
            );
            if (authentication.isAuthenticated()) {
                UserDetails usuarioDetail = (UserDetails)
                        authentication.getPrincipal();
                if (customerDetailServices.getUserDetail().getActive()) {
                    token = jwtUtil.generateToken(user, usuarioDetail);
                    return token;
                }
            }
        } catch (BadCredentialsException bad) {
            token.setMsj("Credenciales incorrectas!");
            return null;
        } catch (Exception e) {
            log.error("{}", e);
            token.setMsj("Error innesperado");
            return null;
        }
        return null;
    }

    @Override
    public Boolean findByEmail(String email){
        Optional<User> resultado = Optional.ofNullable(this.userRepository.findByEmail(email));
        User user = new User();
        if(resultado.orElse(null) != null) {
            return  true;
        }
        return false;
    }

    @Override
    public UserDTO registerUser(UserDTO userDTO) {
        User user = new User();
        user.setName(userDTO.getName());
        user.setLastName(userDTO.getLastName());
        user.setEmail(userDTO.getEmail());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setActive(userDTO.getActive());
        user = userRepository.save(user);
        userDTO = new UserDTO(user.getId(),user.getName(),user.getLastName(),user.getEmail(),user.getPassword(),user.getActive());
        return userDTO;
    }

    @Override
    public void deleteById(Integer id){
        this.userRepository.deleteById(id);
    }

    @Override
    public Boolean existsById(Integer id){
        return this.userRepository.existsById(id);
    }

    @Override
    public UserDTO updateUser(UserDTO userDTO) {
        User user = new User();
        user.setId(userDTO.getId());
        user.setName(userDTO.getName());
        user.setLastName(userDTO.getLastName());
        user.setEmail(userDTO.getEmail());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setActive(userDTO.getActive());
        user = userRepository.save(user);
        userDTO = new UserDTO(user.getId(),user.getName(),user.getLastName(),user.getEmail(),user.getPassword(),user.getActive());
        return userDTO;
    }

    @Override
    public UserDTO getUser(Integer id) {
        UserDTO userDTO;
        Optional<User> resultado = this.userRepository.findById(id);
        User user = new User();
        if(resultado.orElse(null) != null) {
            user = resultado.get();
            userDTO = new UserDTO(user.getId(),user.getName(),user.getLastName(),user.getEmail(),user.getPassword(),user.getActive());
            return userDTO;
        }
        return null;
    }
}