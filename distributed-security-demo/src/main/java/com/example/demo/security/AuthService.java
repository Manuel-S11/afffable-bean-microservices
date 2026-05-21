package com.example.demo.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Service;

import com.example.demo.dao.RoleDao;
import com.example.demo.dao.UserDao;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.token.TokenProvider;
import com.nimbusds.jose.JOSEException;

@Service
public class AuthService {
	
	@Autowired
	private UserDao userDao;
	@Autowired
	private RoleDao roleDao;
	@Autowired
	private AuthenticationManager authenticationManger;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
    private TokenProvider tokenProvider;
	
	
	public String login(String userName,String password) throws JOSEException {
		
		var auth = new UsernamePasswordAuthenticationToken(userName, password);
		Authentication authentication = authenticationManger.authenticate(auth);
		SecurityContextHolder.getContext().setAuthentication(authentication);
		
		
		return tokenProvider.createToken(authentication.getName());
//		return "%s succesfully Logined".formatted(authentication.getName());
		
	}
	
	
//	@Transactional
	public String register(String userName, String password, String email) {
		
		User user = new User(userName,passwordEncoder.encode(password),email);
		
		roleDao.findByRoleName("ROLE_USER")
		.ifPresentOrElse(role -> {
			
			user.getRoles().add(role);
			userDao.save(user);
			
		}, () ->{
			
			Role role = new Role();
			role.setRoleName("ROLE_USER");
			user.getRoles().add(roleDao.save(role));
			userDao.save(user);
		});
		
		return "%s registered successfully!".formatted(userName);
	}
	
}
