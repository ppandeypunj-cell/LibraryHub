
package com.library;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        Library library = new Library();
        StudentManagement studentManagement = new StudentManagement();
        IssueRecordManagement records = new IssueRecordManagement();

        while (true) {

            System.out.println("\n===== LIBRARY MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Book");
            System.out.println("2. View All Books");
            System.out.println("3. Search Book");
            System.out.println("4. Update Book");
            System.out.println("5. Delete Book");

            System.out.println("\n===== BOOK ISSUE MANAGEMENT =====");
            System.out.println("6. Issue Book");
            System.out.println("7. Return Book");
            System.out.println("8. View Issue Records");

            System.out.println("\n===== STUDENT MANAGEMENT =====");
            System.out.println("9. Add Student");
            System.out.println("10. View All Students");
            System.out.println("11. Search Student");
            System.out.println("12. Update Student");
            System.out.println("13. Delete Student");

            System.out.println("\n14. Exit");

            System.out.print("\nEnter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    System.out.print("Enter Book ID: ");
                    int bookId = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter Book Name: ");
                    String bookName = sc.nextLine();

                    System.out.print("Enter Author Name: ");
                    String author = sc.nextLine();

                    library.addBook(new Book(bookId, bookName, author));
                    break;

                case 2:
                    library.displayBooks();
                    break;

                case 3:
                    System.out.print("Enter Book ID: ");
                    library.searchBook(sc.nextInt());
                    break;

                case 4:
                    System.out.print("Enter Book ID: ");
                    int updateBookId = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter New Book Name: ");
                    String newBookName = sc.nextLine();

                    System.out.print("Enter New Author Name: ");
                    String newAuthor = sc.nextLine();

                    library.updateBook(updateBookId, newBookName, newAuthor);
                    break;

                case 5:
                    System.out.print("Enter Book ID: ");
                    library.deleteBook(sc.nextInt());
                    break;

                case 6:
                    System.out.print("Enter Student ID: ");
                    int issueStudentId = sc.nextInt();

                    System.out.print("Enter Book ID: ");
                    int issueBookId = sc.nextInt();

                    records.issueBook(issueStudentId, issueBookId);
                    break;

                case 7:
                    System.out.print("Enter Book ID to return: ");
                    int returnBookId = sc.nextInt();

                    records.returnBook(returnBookId);
                    break;

                case 8:
                    records.displayIssueRecords();
                    break;

                case 9:
                    System.out.print("Enter Student ID: ");
                    int studentId = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter Student Name: ");
                    String studentName = sc.nextLine();

                    System.out.print("Enter Email: ");
                    String email = sc.nextLine();

                    System.out.print("Enter Phone: ");
                    String phone = sc.nextLine();

                    Student student = new Student(
                            studentId, studentName, email, phone
                    );

                    studentManagement.addStudent(student);
                    break;

                case 10:
                    studentManagement.displayStudents();
                    break;

                case 11:
                    System.out.print("Enter Student ID: ");
                    studentManagement.searchStudent(sc.nextInt());
                    break;

                case 12:
                    System.out.print("Enter Student ID: ");
                    int updateStudentId = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter New Student Name: ");
                    String newStudentName = sc.nextLine();

                    System.out.print("Enter New Email: ");
                    String newEmail = sc.nextLine();

                    System.out.print("Enter New Phone: ");
                    String newPhone = sc.nextLine();

                    studentManagement.updateStudent(
                            updateStudentId,
                            newStudentName,
                            newEmail,
                            newPhone
                    );
                    break;

                case 13:
                    System.out.print("Enter Student ID: ");
                    studentManagement.deleteStudent(sc.nextInt());
                    break;

                case 14:
                    System.out.println("Thank you for using Library System!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }
    }
}
