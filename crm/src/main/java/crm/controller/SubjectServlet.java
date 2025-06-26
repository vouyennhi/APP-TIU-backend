package crm.controller;

import crm.common.Constant;
import crm.model.Subject;
import crm.payload.ResponseData;
import crm.service.SubjectService;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@WebServlet(urlPatterns = {Constant.URL_SUBJECT_ADD, Constant.URL_SUBJECT_DELETE, Constant.URL_SUBJECT_EDIT})
public class SubjectServlet extends HttpServlet {

    private SubjectService subjectService = new SubjectService();
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<Subject> subjects = subjectService.getAllSubjects();
            
            ResponseData data = new ResponseData();
    		Gson gson = new Gson();
    		resp.setContentType("application/json");
    		resp.setCharacterEncoding("UTF-8");
    		PrintWriter printWriter = resp.getWriter();
    		data.setSuccess(true);
    		data.setDescription("Lấy danh sách môn học thành công!");
    		data.setData(subjects);
    		String json = gson.toJson(data);
    		printWriter.print(json);
    		printWriter.flush();

        } catch (Exception e) {
            // Nếu có lỗi, trả về mã lỗi 500
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error retrieving subjects");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        try {
            switch (path) {
                case Constant.URL_SUBJECT_ADD:
                    handleCreate(req, out);
                    break;
                case Constant.URL_SUBJECT_EDIT:
                    handleUpdate(req, out);
                    break;
                case Constant.URL_SUBJECT_DELETE:
                    handleDelete(req, out);
                    break;
                default:
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Unknown endpoint");
            }
        } catch (Exception e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Server error: " + e.getMessage());
        }
    }

    private void handleCreate(HttpServletRequest req, PrintWriter printWriter) throws Exception {
        Subject subject = new Subject();

        subject.setSubject_name(req.getParameter("subject_name"));
        subject.setRoom_id(Integer.parseInt(req.getParameter("room_id")));
        subject.setTeacher_id(Integer.parseInt(req.getParameter("teacher_id")));
        subject.setPeriods_per_day(Integer.parseInt(req.getParameter("periods_per_day")));
        subject.setWeek_pattern(Boolean.parseBoolean(req.getParameter("week_pattern")));

        // START TIMES
        String[] startTimeParams = req.getParameterValues("start_times");
        if (startTimeParams != null && startTimeParams.length > 0) {
            ArrayList<Timestamp> startTimes = new ArrayList<>();
            for (String s : startTimeParams) {
                LocalDateTime ldt = LocalDateTime.parse(s, DATE_TIME_FORMATTER);
                startTimes.add(Timestamp.valueOf(ldt));
            }
            subject.setStart_times(startTimes);
        }

        // END DATE
        String endDateStr = req.getParameter("end_date");
        if (endDateStr != null && !endDateStr.isEmpty()) {
            subject.setEnd_date(Timestamp.valueOf(LocalDate.parse(endDateStr, DATE_FORMATTER).atStartOfDay()));
        }

        // STUDENT IDS
        String[] studentIdsStr = req.getParameterValues("student_ids");
        if (studentIdsStr != null && studentIdsStr.length > 0) {
            List<Integer> studentIds = new ArrayList<>();
            for (String s : studentIdsStr) {
                studentIds.add(Integer.parseInt(s));
            }
            subject.setStudent_ids(studentIds);
        }

        boolean success = subjectService.addSubject(subject);
        ResponseData data = new ResponseData();
		Gson gson = new Gson();
		data.setSuccess(success);
		data.setDescription(success ? "Thêm môn học thành công!" : "Thêm môn học thất bại!");
		data.setData("");
		String json = gson.toJson(data);
		printWriter.print(json);
		printWriter.flush();
    }

    private void handleUpdate(HttpServletRequest req, PrintWriter printWriter) throws Exception {
        Subject subject = new Subject();

        subject.setId(Integer.parseInt(req.getParameter("id")));
        subject.setSubject_name(req.getParameter("subject_name"));
        subject.setRoom_id(Integer.parseInt(req.getParameter("room_id")));
        subject.setTeacher_id(Integer.parseInt(req.getParameter("teacher_id")));
        subject.setPeriods_per_day(Integer.parseInt(req.getParameter("periods_per_day")));
        subject.setWeek_pattern(Boolean.parseBoolean(req.getParameter("week_pattern")));

        // START TIMES
        String[] startTimeParams = req.getParameterValues("start_times");
        if (startTimeParams != null && startTimeParams.length > 0) {
            ArrayList<Timestamp> startTimes = new ArrayList<>();
            for (String s : startTimeParams) {
                startTimes.add(Timestamp.valueOf(LocalDateTime.parse(s, DATE_TIME_FORMATTER)));
            }
            subject.setStart_times(startTimes);
        }

        // END DATE
        String endDateStr = req.getParameter("end_date");
        if (endDateStr != null && !endDateStr.isEmpty()) {
            subject.setEnd_date(Timestamp.valueOf(LocalDate.parse(endDateStr, DATE_FORMATTER).atStartOfDay()));
        }

        // STUDENT IDS
        String[] studentIdsStr = req.getParameterValues("student_ids");
        if (studentIdsStr != null && studentIdsStr.length > 0) {
            List<Integer> studentIds = new ArrayList<>();
            for (String s : studentIdsStr) {
                studentIds.add(Integer.parseInt(s));
            }
            subject.setStudent_ids(studentIds);
        }

        boolean success = subjectService.updateSubject(subject);
        ResponseData data = new ResponseData();
		Gson gson = new Gson();
		data.setSuccess(success);
		data.setDescription(success ? "Chỉnh sửa môn học thành công!" : "Chỉnh sửa môn học thất bại!");
		data.setData("");
		String json = gson.toJson(data);
		printWriter.print(json);
		printWriter.flush();
    }


    private void handleDelete(HttpServletRequest req, PrintWriter printWriter) throws Exception {
        String idStr = req.getParameter("id");
        ResponseData data = new ResponseData();
		Gson gson = new Gson();
		
        if (idStr == null || idStr.isEmpty()) {
        	data.setSuccess(false);
    		data.setDescription("Không tồn tại mssv!");
    		data.setData("");
    		String json = gson.toJson(data);
    		printWriter.print(json);
    		printWriter.flush();
            return;
        }
        
        int id = Integer.parseInt(idStr);
        boolean success = subjectService.deleteSubjectById(id);
        
		data.setSuccess(success);
		data.setDescription(success ? "Xoá môn học thành công!" : "Xoá môn học thất bại!");
		data.setData("");
		String json = gson.toJson(data);
		printWriter.print(json);
		printWriter.flush();
    }
}