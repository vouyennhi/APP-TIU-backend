package crm.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Subject {
    private int id;                        
    private int room_id;                    
    private String subject_name;           
    private int teacher_id;               
    private ArrayList<Timestamp> start_times;   
    private int periods_per_day;             
    private boolean week_pattern;          
    private Timestamp end_date;
    private List<Integer> student_ids;
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public int getRoom_id() {
		return room_id;
	}
	public void setRoom_id(int room_id) {
		this.room_id = room_id;
	}
	public String getSubject_name() {
		return subject_name;
	}
	public void setSubject_name(String subject_name) {
		this.subject_name = subject_name;
	}
	public int getTeacher_id() {
		return teacher_id;
	}
	public void setTeacher_id(int teacher_id) {
		this.teacher_id = teacher_id;
	}
	public ArrayList<Timestamp> getStart_times() {
		return start_times;
	}
	public void setStart_times(ArrayList<Timestamp> start_times) {
		this.start_times = start_times;
	}
	public int getPeriods_per_day() {
		return periods_per_day;
	}
	public void setPeriods_per_day(int periods_per_day) {
		this.periods_per_day = periods_per_day;
	}
	public boolean isWeek_pattern() {
		return week_pattern;
	}
	public void setWeek_pattern(boolean week_pattern) {
		this.week_pattern = week_pattern;
	}
	public Timestamp getEnd_date() {
		return end_date;
	}
	public void setEnd_date(Timestamp end_date) {
		this.end_date = end_date;
	}
	public List<Integer> getStudent_ids() {
		return student_ids;
	}
	public void setStudent_ids(List<Integer> student_ids) {
		this.student_ids = student_ids;
	}
    
	
}