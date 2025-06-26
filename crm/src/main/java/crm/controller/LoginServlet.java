package crm.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Date;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import crm.common.Constant;
import crm.payload.ResponseData;
import crm.service.LoginService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "Login", urlPatterns = {Constant.URL_LOGIN, Constant.URL_LOGOUT})
public class LoginServlet extends HttpServlet {
	
	private LoginService loginService = new LoginService();
	
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		String urlPath = req.getServletPath();
		
		switch (urlPath) {
		case Constant.URL_LOGIN: {
			login(req, resp);
			break;
		}
		case Constant.URL_LOGOUT: {
			logout(req, resp);
			break;
		}
		default:
			throw new IllegalArgumentException("Unexpected value: " + urlPath);
		}
	}

	private void logout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		Cookie jwtCookie = new Cookie("jwt_token", "");
	    jwtCookie.setHttpOnly(true);
	    jwtCookie.setPath("/"); // Đảm bảo trùng path với cookie gốc
	    jwtCookie.setMaxAge(0); // Xóa cookie ngay lập tức

	    resp.addCookie(jwtCookie);

	    ResponseData data = new ResponseData();
		Gson gson = new Gson();
		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");
		PrintWriter printWriter = resp.getWriter();
		data.setSuccess(true);
		data.setDescription("Đăng xuất thành công!");
		data.setData("");
		String json = gson.toJson(data);
		printWriter.print(json);
		printWriter.flush();
		
	}

	private void login(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String mssv = req.getParameter("mssv");
		String password = req.getParameter("password");
		boolean isLogin = loginService.checkLogin(mssv, password);
		
		ResponseData data = new ResponseData();
		Gson gson = new Gson();
		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");
		PrintWriter printWriter = resp.getWriter();
		
		if (isLogin) {
			Algorithm algorithm = Algorithm.HMAC256(Constant.SECRET_KEY);

            // Thời gian hiện tại và hết hạn token (vd 24h)
            long nowMillis = System.currentTimeMillis();
            Date issuedAt = new Date(nowMillis);
            Date expiresAt = new Date(nowMillis + 24 * 60 * 60 * 1000L);

            // Tạo token
            String token = JWT.create()
                    .withIssuer("crm-system")
                    .withSubject(mssv)
                    .withIssuedAt(issuedAt)
                    .withExpiresAt(expiresAt)
                    .sign(algorithm);

            // Tạo cookie chứa token JWT
            Cookie jwtCookie = new Cookie("jwt_token", token);
            jwtCookie.setHttpOnly(true);
            jwtCookie.setPath("/");
            jwtCookie.setMaxAge(24 * 60 * 60); 
            resp.addCookie(jwtCookie);

    		data.setSuccess(isLogin);
    		data.setDescription("Đăng nhập thành công!");
    		data.setData("");
    		String json = gson.toJson(data);
    		printWriter.print(json);
        } else {
        	data.setSuccess(false);
    		data.setDescription("Đăng nhập thất bại!");
    		data.setData("");
    		String json = gson.toJson(data);
    		printWriter.print(json);
        }

		printWriter.flush();
		
	}
}
