package crm.service;

import java.util.List;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.interfaces.DecodedJWT;

import crm.common.Constant;
import crm.model.Student;
import crm.repository.CicoRepository;
import crm.repository.StudentRepository;

public class StudentService {
    private StudentRepository studentRepository = new StudentRepository();
    private CicoRepository cicoRepository = new CicoRepository();

    public boolean addStudent(Student student) {
        return studentRepository.addStudent(student) > 0;
    }

    public boolean updateStudent(Student student) {
        return studentRepository.updateStudent(student) > 0;
    }

    public boolean deleteStudent(String mssv) {
        return studentRepository.deleteStudentByMssv(mssv);
    }
    public List<Student> getAllStudents() {
        return studentRepository.getAllStudents();
    }

    
    public Student getStudentFromToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(Constant.SECRET_KEY);  
            DecodedJWT decodedJWT = JWT.require(algorithm)
                    .withIssuer("crm-system") 
                    .build()
                    .verify(token); 

            String mssv = decodedJWT.getSubject(); 

            Student student = studentRepository.getStudentById(mssv); 

            return student;
        } catch (JWTDecodeException exception) {
            exception.printStackTrace();
            return null;  
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
	public boolean checkInCheckOut(String student_token, int room_id, int subject_id) {
		Student student = getStudentFromToken(student_token);
		return (cicoRepository.getCicoByStudentIdAndRoomIdCurrent(student.getId(), room_id, subject_id).size() > 0 ? cicoRepository.updateCico(student.getId(), room_id, subject_id, 0) : cicoRepository.addCico(student.getId(), room_id, subject_id)) > 0 ;
	}

}