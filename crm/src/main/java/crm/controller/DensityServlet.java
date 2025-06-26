package crm.controller;

import crm.common.Constant;
import crm.model.Room;
import crm.payload.ResponseData;
import crm.service.DensityService;
import crm.service.DensityService.RoomDensityInfo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import com.google.gson.Gson;

@WebServlet(name = "Density", urlPatterns = Constant.URL_DENSITY)
public class DensityServlet extends HttpServlet {

    private DensityService densityService = new DensityService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        ResponseData data = new ResponseData();
		Gson gson = new Gson();
		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");
		PrintWriter printWriter = resp.getWriter();
        try {
            // Lấy danh sách các phòng học với mật độ
            List<RoomDensityInfo> roomDensityList = densityService.getRoomDensityList();
//            List<Room> roomDensityList = densityService.getRoomDensityList();

    		data.setSuccess(true);
    		data.setDescription("Lấy danh sách phòng học thành công!");
    		data.setData(roomDensityList);
    		String json = gson.toJson(data);
    		printWriter.print(json);
    		printWriter.flush();
        } catch (Exception e) {
    		data.setSuccess(false);
    		data.setDescription("Lỗi máy chủ: " + e.getMessage());
    		data.setData("");
    		String json = gson.toJson(data);
    		printWriter.print(json);
    		printWriter.flush();
    		
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi máy chủ: " + e.getMessage());
        }
    }

}