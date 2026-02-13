package controller;

import exception.StudentException;
import model.dto.StudentRequestDto;
import model.dto.StudentResponseDto;
import model.service.StudentService;
import view.StudentView;

public class StudentController {
    private final StudentView studentView;
    private final StudentService studentService;

    public StudentController(StudentView studentView, StudentService studentService) {
        this.studentView = studentView;
        this.studentService = studentService;
    }

    public void create(){
        try {
            StudentRequestDto request = studentView.displayStudentCreateDto();
            StudentResponseDto studentResponseDto = studentService.createStudent(request);
            studentView.displaySingleStudent(studentResponseDto);
            System.out.println("\n✓ Student created successfully!");

        } catch (StudentException e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n✗ Unexpected error: " + e.getMessage());
        }
    }

    public void update() {
        try {
            int id = studentView.getStudentIdForUpdate();

            // First, show the current student data
            StudentResponseDto currentStudent = studentService.getStudentById(id);
            System.out.println("\nCurrent Student Information:");
            studentView.displaySingleStudent(currentStudent);

            // Get new data
            StudentRequestDto request = studentView.displayStudentUpdateDto();
            StudentResponseDto updatedStudent = studentService.updateStudent(id, request);

            System.out.println("\nUpdated Student Information:");
            studentView.displaySingleStudent(updatedStudent);
            System.out.println("\n✓ Student updated successfully!");

        } catch (StudentException e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n✗ Unexpected error: " + e.getMessage());
        }
    }

    public void removeById(){
        try {
            int id = studentView.deleteStudent();
            studentService.removeStudentById(id);
            System.out.println("\n✓ Student removed successfully!");

        } catch (StudentException e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n✗ Unexpected error: " + e.getMessage());
        }
    }

    public void showAllStudents(){
        try {
            // Get pagination parameters from view
            int[] pagination = studentView.getPaginationParams();
            int offset = pagination[0];
            int limit = pagination[1];

            studentView.displayStudentList(studentService.getAllStudents(offset, limit));

        } catch (StudentException e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n✗ Unexpected error: " + e.getMessage());
        }
    }

    public void run(){
        while (true){
            int option = studentView.showMenuAndGetOption();
            switch (option) {
                case 1 -> create();
                case 2 -> showAllStudents();
                case 3 -> update();
                case 4 -> removeById();
                case 0 -> {
                    System.out.println("\nThank you for using Student Management System!");
                    System.out.println("Exiting...");
                    System.exit(0);
                }
                default -> System.out.println("\n✗ Invalid option! Please try again.");
            }
        }
    }
}