package crm.controller;

import java.io.IOException;
import java.io.PrintWriter;

import com.google.gson.Gson;

import crm.payload.ResponseData;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "helloServlet", urlPatterns = ("/hello"))
public class HelloServlet extends HttpServlet {
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
//		resp.getWriter().append("Hello");
		ResponseData data = new ResponseData();
		data.setSuccess(true);
		data.setDescription("Hello");
		data.setData("");

		Gson gson = new Gson();
		String json = gson.toJson(data);
		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");
		PrintWriter printWriter = resp.getWriter();
		System.out.println(json);
		printWriter.print(json);
		printWriter.flush();
	}
}
