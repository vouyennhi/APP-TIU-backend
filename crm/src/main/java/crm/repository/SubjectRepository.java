package crm.repository;

import java.sql.Connection;
import crm.config.PostgresConnection;
import crm.model.Subject;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class SubjectRepository {

    public boolean addSubject(Subject subject) throws Exception {
        try (Connection connection = PostgresConnection.getConnection()) {
            String sql = "INSERT INTO subjects (room_id, subject_name, teacher_id, start_times, periods_per_day, week_pattern, end_date, student_ids) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = connection.prepareStatement(sql);

            stmt.setInt(1, subject.getRoom_id());
            stmt.setString(2, subject.getSubject_name());
            stmt.setInt(3, subject.getTeacher_id());

            // Chuyển LocalDateTime[] sang java.sql.Timestamp[]
            ArrayList<Timestamp> startTimes = subject.getStart_times();
            if (startTimes != null) {
            	Timestamp[] timestamps = new Timestamp[startTimes.size()];
            	for (int i = 0; i < startTimes.size(); i++) {
            	    timestamps[i] = startTimes.get(i);
            	}
                Array sqlArray = connection.createArrayOf("timestamp", timestamps);
                stmt.setArray(4, sqlArray);
            } else {
                stmt.setNull(4, Types.ARRAY);
            }

            stmt.setInt(5, subject.getPeriods_per_day());
            stmt.setBoolean(6, subject.isWeek_pattern());

            Timestamp endDate = subject.getEnd_date();
            if (endDate != null) {
                stmt.setTimestamp(7, endDate);  
            } else {
                stmt.setNull(7, Types.TIMESTAMP);
            }

            List<Integer> studentIds = subject.getStudent_ids();
            if (studentIds != null) {
                Integer[] studentIdsArray = studentIds.toArray(new Integer[0]);
                Array sqlArray = connection.createArrayOf("integer", studentIdsArray);
                stmt.setArray(8, sqlArray);
            } else {
                stmt.setNull(8, Types.ARRAY);
            }

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateSubject(Subject subject) throws Exception {
        try (Connection connection = PostgresConnection.getConnection()) {
            String sql = "UPDATE subjects SET room_id = ?, subject_name = ?, teacher_id = ?, start_times = ?, " +
                         "periods_per_day = ?, week_pattern = ?, end_date = ?, student_ids = ? WHERE id = ?";
            PreparedStatement stmt = connection.prepareStatement(sql);

            stmt.setInt(1, subject.getRoom_id());
            stmt.setString(2, subject.getSubject_name());
            stmt.setInt(3, subject.getTeacher_id());

            ArrayList<Timestamp> startTimes = subject.getStart_times();
            if (startTimes != null) {
                Timestamp[] timestamps = new Timestamp[startTimes.size()];
                for (int i = 0; i < startTimes.size(); i++) {
                    timestamps[i] = startTimes.get(i);
                }
                Array sqlArray = connection.createArrayOf("timestamp", timestamps);
                stmt.setArray(4, sqlArray);
            } else {
                stmt.setNull(4, Types.ARRAY);
            }

            stmt.setInt(5, subject.getPeriods_per_day());
            stmt.setBoolean(6, subject.isWeek_pattern());

            Timestamp endDate = subject.getEnd_date();
            if (endDate != null) {
                stmt.setTimestamp(7, endDate);
            } else {
                stmt.setNull(7, Types.TIMESTAMP);
            }

            List<Integer> studentIds = subject.getStudent_ids();
            if (studentIds != null) {
                Integer[] studentIdsArray = studentIds.toArray(new Integer[0]);
                Array sqlArray = connection.createArrayOf("integer", studentIdsArray);
                stmt.setArray(8, sqlArray);
            } else {
                stmt.setNull(8, Types.ARRAY);
            }

            stmt.setInt(9, subject.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }


    public boolean deleteSubjectById(int id) throws Exception {
        try (Connection connection = PostgresConnection.getConnection()) {
            String sql = "DELETE FROM subjects WHERE id = ?";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Subject> getAllSubjects() throws Exception {
        List<Subject> list = new ArrayList<>();
        try (Connection connection = PostgresConnection.getConnection()) {
            String sql = "SELECT * FROM subjects";
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Subject subject = new Subject();

                subject.setId(rs.getInt("id"));
                subject.setRoom_id(rs.getInt("room_id"));
                subject.setSubject_name(rs.getString("subject_name"));
                subject.setTeacher_id(rs.getInt("teacher_id"));
                subject.setPeriods_per_day(rs.getInt("periods_per_day"));
                subject.setWeek_pattern(rs.getBoolean("week_pattern"));

                Timestamp sqlEndDate = rs.getTimestamp("end_date");
                subject.setEnd_date(sqlEndDate);

                Array startTimesArray = rs.getArray("start_times");
                if (startTimesArray != null) {
                    Timestamp[] times = (Timestamp[]) startTimesArray.getArray();
                    ArrayList<Timestamp> startTimesList = new ArrayList<>();
                    for (Timestamp t : times) {
                        startTimesList.add(t);
                    }
                    subject.setStart_times(startTimesList);
                } else {
                    subject.setStart_times(null);
                }

                Array studentIdsArray = rs.getArray("student_ids");
                if (studentIdsArray != null) {
                    Integer[] studentIds = (Integer[]) studentIdsArray.getArray();
                    subject.setStudent_ids(new ArrayList<>(Arrays.asList(studentIds)));
                } else {
                    subject.setStudent_ids(null);
                }

                list.add(subject);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

}
