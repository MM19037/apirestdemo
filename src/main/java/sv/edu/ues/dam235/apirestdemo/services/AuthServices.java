package sv.edu.ues.dam235.apirestdemo.services;

import sv.edu.ues.dam235.apirestdemo.dtos.TokenDTO;
import sv.edu.ues.dam235.apirestdemo.dtos.UserDTO;

public interface AuthServices {
    public TokenDTO login(String user, String pass);
    public UserDTO registerUser(UserDTO user);
    public void deleteById(Integer id);
    public Boolean existsById(Integer id);
    public UserDTO updateUser(UserDTO userDTO);
    public UserDTO getUser(Integer id);
    public Boolean findByEmail(String email);
}