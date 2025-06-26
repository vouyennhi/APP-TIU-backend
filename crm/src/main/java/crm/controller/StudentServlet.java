package crm.controller;

import crm.common.Constant;
import crm.model.Student;
import crm.model.Teacher;
import crm.payload.ResponseData;
import crm.service.StudentService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;

@WebServlet(urlPatterns = {Constant.URL_STUDENT_ADD, Constant.URL_STUDENT_DELETE, Constant.URL_STUDENT_EDIT, Constant.URL_STUDENT_CICO})
public class StudentServlet extends HttpServlet {
    private StudentService studentService = new StudentService();
    
    @Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		List<Student> list = new ArrayList<>();
		list = studentService.getAllStudents();
		
		ResponseData data = new ResponseData();
		data.setSuccess(list.size() > 0 ? true : false);
		data.setDescription("");
		data.setData(list);

		Gson gson = new Gson();
		String json = gson.toJson(list);
		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");
		PrintWriter printWriter = resp.getWriter();
		System.out.println(json);
		printWriter.print(json);
		printWriter.flush();
	}
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        
		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");
		PrintWriter printWriter = resp.getWriter();

        try {
            switch (path) {
                case Constant.URL_STUDENT_ADD:
                    handleCreate(req, printWriter);
                    break;
                case Constant.URL_STUDENT_EDIT:
                    handleUpdate(req, printWriter);
                    break;
                case Constant.URL_STUDENT_DELETE:
                    handleDelete(req, printWriter);
                    break;
                case Constant.URL_STUDENT_CICO:
                    handleCico(req, resp);
                    break;
                default:
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Lỗi!");
            }
        } catch (Exception e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi server: " + e.getMessage());
        }
    }

    private void handleCico(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Cookie[] cookies = req.getCookies();
        String token = null;
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("jwt_token".equals(cookie.getName())) {
                    token = cookie.getValue();
                    break;
                }
            }
        }

        if (token == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Không tìm thấy token!");
            return; 
        }

        int room_id = Integer.parseInt(req.getParameter("room_id"));
        int subject_id = Integer.parseInt(req.getParameter("subject_id"));
        
        boolean success = studentService.checkInCheckOut(token, room_id, subject_id);
        ResponseData data = new ResponseData();
        PrintWriter printWriter = resp.getWriter();
        Gson gson = new Gson();
        
        data.setSuccess(success);
        data.setDescription(success ? "Điểm danh thành công!" : "Điểm danh thất bại!");
        data.setData(""); 

        String json = gson.toJson(data);
        printWriter.print(json);
        printWriter.flush();  
    }

	private void handleCreate(HttpServletRequest req, PrintWriter printWriter) throws Exception {
        Student student = new Student();
        student.setMssv(req.getParameter("mssv"));
        student.setName(req.getParameter("name"));
        student.setGender(req.getParameter("gender"));
        student.setPassword(req.getParameter("password"));
        student.setMajor(req.getParameter("major"));

        boolean success = studentService.addStudent(student);
        ResponseData data = new ResponseData();
		Gson gson = new Gson();
		data.setSuccess(success);
		data.setDescription("Thêm sinh viên thành công!");
		data.setData("");
		String json = gson.toJson(data);
		printWriter.print(json);
		printWriter.flush();
    }

    private void handleUpdate(HttpServletRequest req, PrintWriter printWriter) throws Exception {
        Student student = new Student();
        student.setMssv(req.getParameter("mssv"));
        student.setName(req.getParameter("name"));
        student.setGender(req.getParameter("gender"));
        student.setPassword(req.getParameter("password"));
        student.setMajor(req.getParameter("major"));

        boolean success = studentService.updateStudent(student);
        ResponseData data = new ResponseData();
		Gson gson = new Gson();
		data.setSuccess(success);
		data.setDescription("Chỉnh sửa sinh viên thành công!");
		data.setData("");
		String json = gson.toJson(data);
		printWriter.print(json);
		printWriter.flush();
    }

    private void handleDelete(HttpServletRequest req, PrintWriter printWriter) throws Exception {
        String mssv = req.getParameter("mssv");
        ResponseData data = new ResponseData();
		Gson gson = new Gson();
		
        if (mssv == null || mssv.isEmpty()) {
        	data.setSuccess(false);
    		data.setDescription("Không tồn tại mssv!");
    		data.setData("");
    		String json = gson.toJson(data);
    		printWriter.print(json);
    		printWriter.flush();
            return;
        }
        
        boolean success = studentService.deleteStudent(mssv);
        
		data.setSuccess(success);
		data.setDescription("Xoá sinh viên thành công!");
		data.setData("");
		String json = gson.toJson(data);
		printWriter.print(json);
		printWriter.flush();
    }
}