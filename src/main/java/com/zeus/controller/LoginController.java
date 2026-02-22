package com.zeus.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
public class LoginController {

	// 에러 메시지와 로그아웃 메시지를 파라미터로 사용한다.
	@GetMapping("/login")
	public String loginForm(String error, String logout, Model model) {

		if (error != null) {
			log.info("login error param received: {}", error);
			model.addAttribute("error", "로그인 에러!!!");
		}

		if (logout != null) {
			log.info("logout param received: {}", logout);
			model.addAttribute("logout", "로그아웃!!!");
		}

		return "loginForm";
	}

}
