import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

abstract class User{
    String name;
    int age;
    String address;
    String email;
    String ID;
}
class Student extends User{
    final String reset = "\u001B[0m";
    final String red = "\u001B[31m";
    final String green = "\u001B[32m";
    final String white = "\u001B[97m";
    final String bgreset = "\u001B[49m";
    final String bgblack = "\u001B[100m";
    int batch;
    int scholarship = 0;
    ArrayList<CourseMarks> enrolledcourses = new ArrayList<>();
    public Student(String id, String n, int a, String add, String mail, int b){
        name = n;
        age = a;
        address = add;
        email = mail;
        ID = id;
        batch = b;
    }
    public Student(){

    }
    Scanner input = new Scanner(System.in);
    public void setStudentInformation(String filename, Student s){
        filename = filename+".txt";
        File file = new File(filename);
        try {
            Scanner scanner = new Scanner(file);
            s.ID = scanner.nextLine();
            s.name = scanner.nextLine();
            s.age = Integer.parseInt(scanner.
                    nextLine());
            s.address = scanner.nextLine();
            s.email = scanner.nextLine();
            s.batch = Integer.parseInt(scanner.
                    nextLine());
            scanner.close();
        }
        catch (FileNotFoundException e){
            System.out.println(red+"An unexpected error occurred. Please try again."+reset);
        }
    }
    public void ViewRegisteredCourses(Student s){
        System.out.println(bgblack+white+" View Registered Courses "+bgreset+reset);
        System.out.println(" ");
        System.out.println(white+"Your enrolled courses are: "+reset);
        try {
            for (CourseMarks course : s.enrolledcourses){
                System.out.println(course.coursecode + " " + course.coursename);
            }
        }
        catch (NullPointerException e){
            System.out.println(red+"ERROR!");
            System.out.println("Registered Courses can not be viewed at the moment. Please try again."+reset);
        }
    }
    public int checkcredithours(Student s){
        int credits = 0;
        for (CourseMarks course : s.enrolledcourses){
            credits = credits + course.credithours;
        }
        return credits;
    }
    public int availablecourses(Student s, int registeredcredits, ArrayList<CourseMarks> allcourses){
        ArrayList<CourseMarks> availablecourses = new ArrayList<>();
        for(int i=0;i< allcourses.size();i++){
            boolean found = false;
            for(int j=0;j< enrolledcourses.size();j++){
                if(allcourses.get(i).coursename.equals(enrolledcourses.get(j).coursename)){
                    found = true;
                }
            }
            if(!found){
                availablecourses.add(allcourses.get(i));
            }
        }

        int option;
        while (true) {
            try {
                System.out.println(white+"Please select among the available courses to register: "+reset);
                for(int i=0;i<availablecourses.size();i++){
                    System.out.println(i+1+": "+availablecourses.get(i).coursecode+" "+availablecourses.get(i).coursename);
                }
                option = input.nextInt();
                System.out.println(" ");
                break;
            } catch (Exception e) {
                System.out.println(red+"ERROR!");
                System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                input.nextLine();

            }
        }
        if(option<1||option>availablecourses.size()){
            System.out.println(red+"ERROR!");
            System.out.println("Please enter a valid option"+reset);
            availablecourses(s, registeredcredits, allcourses);
        }
        else{
            enrolledcourses.add(availablecourses.get(option-1));
            System.out.println(green+"You have successfully registered "+availablecourses.get(option-1).coursename+reset);
            registeredcredits = registeredcredits + availablecourses.get(option-1).credithours;
        }
        return registeredcredits;
    }
    public void RegisterCourse(Student s, boolean registrationperiod, ArrayList<CourseMarks> allcourses){
        System.out.println(bgblack+white+" Register Course "+reset+bgreset);
        System.out.println(" ");
        if(registrationperiod){
            int registeredcredits = checkcredithours(s);
            if(registeredcredits<10){
                registeredcredits = availablecourses(s, registeredcredits, allcourses);
                if(registeredcredits<10){

                    System.out.println(white+"Please select an option to proceed:"+reset);
                    System.out.println("1: Continue to register more courses");
                    System.out.println("2: Exit registration process");
                    int choice = input.nextInt();
                    if(choice==1){
                        RegisterCourse(s, registrationperiod, allcourses);
                    }
                    else if(choice!=2){
                        System.out.println(red+"ERROR! Invalid option chosen."+reset);
                        System.out.println("Exiting Registration Process.");
                    }
                }
            }
            else{
                System.out.println(red+"You have reached your credit hours limit which is 10."+reset);
                System.out.println("You cannot register any new course at the moment.");
            }
        }
        else{
            System.out.println(red+"Registration Period is currently closed. You cannot register any new courses at the moment."+reset);
        }
    }
    public void courseattendance(Student s, int index){
        int present = 0;
        int absent = 0;
        int marked = 0;
        for(int i=0;i<10;i++){
            if(s.enrolledcourses.get(index).attendance[i]=='P'||s.enrolledcourses.get(index).attendance[i]=='L'){
                present++;
                marked++;
            }
            else if(s.enrolledcourses.get(index).attendance[i]=='A'){
                absent++;
                marked++;
            }
        }
        float percentage = ((float) present/marked)*100;
        System.out.println(white+"Displaying Attendance for: "+s.enrolledcourses.get(index).coursecode+" "+s.enrolledcourses.get(index).coursename+reset);
        System.out.println(" ");
        System.out.printf("Attendance Percentage: %.2f\n", percentage);
        System.out.println(" ");
        System.out.println(white+"   DATE    P/A/L"+reset);
        int d = 2;
        for(int i=0;i<marked;i++){
            System.out.println("0"+d+" February  "+s.enrolledcourses.get(index).attendance[i]);
            d++;
        }
        System.out.println(" ");
    }
    public void ViewAttendance(Student s){
        System.out.println(bgblack+white+" View Attendance "+bgreset+reset);
        System.out.println(" ");
        int option;
        while (true) {
            try {
                System.out.println(white+"Select the course to view attendance for:"+reset);
                for(int i=0;i<s.enrolledcourses.size();i++){
                    System.out.println(i+1+":"+s.enrolledcourses.get(i).coursecode+" "+s.enrolledcourses.get(i).coursename);
                }
                option = input.nextInt();
                break;
            } catch (Exception e) {
                System.out.println(red+"ERROR!");
                System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                input.nextLine();

            }
        }

        option--;
        if(option<0||option>s.enrolledcourses.size()-1){
            System.out.println(red+"ERROR!");
            System.out.println("Invalid option entered. Please try again."+reset);
            ViewAttendance(s);
        }
        else{
            courseattendance(s, option);

            int choice ;
            while (true) {
                try {
                    System.out.println(white+"Please select an option to proceed:"+reset);
                    System.out.println("1: View attendance of any other registered course");
                    System.out.println("2: Exit to menu");
                    choice = input.nextInt();
                    System.out.println(" ");
                    break;
                } catch (Exception e) {
                    System.out.println(red+"ERROR!");
                    System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                    input.nextLine();

                }
            }
            if(choice==1){
                ViewAttendance(s);
            }
            else if(choice!=2){
                System.out.println(red+"ERROR! Invalid option chosen."+reset);
                System.out.println("Exiting to menu");
            }
        }
    }
    public void viewcoursemarks(Student s, int index){
        System.out.println(white+"Course Marks for "+s.enrolledcourses.get(index).coursecode+" "+s.enrolledcourses.get(index).coursename+white);
        System.out.println(" ");
        System.out.println(white+"Assignments: "+reset+s.enrolledcourses.get(index).assignments+"/10");
        System.out.println(white+"Quizzes: "+reset+s.enrolledcourses.get(index).quizzes+"/10");
        System.out.println(white+"Mid Terms: "+reset+s.enrolledcourses.get(index).midterms+"/30");
        System.out.println(white+"Finals: "+reset+s.enrolledcourses.get(index).finals+"/50");
        System.out.println(" ");
    }
    public void ViewMarks(Student s){
        System.out.println(bgblack+white+" View Marks "+reset+bgreset);
        System.out.println(" ");
        int option;
        while (true) {
            try {
                System.out.println(white+"Select the course to view marks for:"+reset);
                for(int i=0;i<s.enrolledcourses.size();i++){
                    System.out.println(i+1+":"+s.enrolledcourses.get(i).coursecode+" "+s.enrolledcourses.get(i).coursename);
                }
                System.out.println(" ");
                option = input.nextInt();
                break;
            } catch (Exception e) {
                System.out.println(red+"ERROR!");
                System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                input.nextLine();

            }
        }
        option--;
        if(option<0||option>s.enrolledcourses.size()-1){
            System.out.println(red+"ERROR!");
            System.out.println("Invalid option entered. Please try again."+reset);
            ViewAttendance(s);
        }
        else{
            viewcoursemarks(s, option);
            int choice;
            while (true) {
                try {
                    System.out.println(white+"Please select an option to proceed:"+reset);
                    System.out.println("1: View marks of any other registered course");
                    System.out.println("2: Exit to menu");
                    choice = input.nextInt();
                    break;
                } catch (Exception e) {
                    System.out.println(red+"ERROR!");
                    System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                    input.nextLine();

                }
            }
            if(choice==1){
                ViewMarks(s);
            }
            else if(choice!=2){
                System.out.println(red+"ERROR! Invalid option chosen."+reset);
                System.out.println("Exiting to menu");
            }
        }
    }
    public float courseGPA(float marks){
        if(marks<=100&&marks>=86){
            return 4.0F;
        }
        else if(marks<86&&marks>=82){
            return 4F;
        }
        else if(marks<82&&marks>=76){
            return 3.67F;
        }
        else if(marks<76&&marks>=72){
            return 3.33F;
        }
        else if(marks<72&&marks>=68){
            return 3.0F;
        }
        else if(marks<68&&marks>=64){
            return 2.67F;
        }
        else if(marks<64&&marks>=60){
            return 2.33F;
        }
        else if(marks<60&&marks>=56){
            return 2F;
        }
        else if(marks<56&&marks>=52){
            return 1.67F;
        }
        else if(marks<52&&marks>=48){
            return 1.33F;
        }
        else{
            return 1.0F;
        }
    }
    public float coursemarks(Student s, int index){
        float marks = s.enrolledcourses.get(index).assignments+s.enrolledcourses.get(index).quizzes+s.enrolledcourses.get(index).midterms+s.enrolledcourses.get(index).finals;
        return marks;
    }
    public void calculateindividualGPA(Student s){
        int option;
        System.out.println(bgblack+white+" Calculate Individual GPA "+bgreset+reset);
        while (true) {
            try {
                System.out.println(white+"Select the course to calculate GPA for:"+reset);
                for(int i=0;i<s.enrolledcourses.size();i++){
                    System.out.println(i+1+":"+s.enrolledcourses.get(i).coursecode+" "+s.enrolledcourses.get(i).coursename);
                }
                System.out.println(" ");
                option = input.nextInt();
                break;
            } catch (Exception e) {
                System.out.println(red+"ERROR!");
                System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                input.nextLine();

            }
        }
        option--;
        if(option<0||option>s.enrolledcourses.size()-1){
            System.out.println(red+"ERROR!");
            System.out.println("Invalid option entered. Please try again."+reset);
            ViewAttendance(s);
        }
        else{
            float marks = coursemarks(s, option);
            float gpa = courseGPA(marks);
            System.out.println(green+"Your GPA for "+s.enrolledcourses.get(option).coursecode+" "+s.enrolledcourses.get(option).coursename+" is "+gpa+reset);
            System.out.println(" ");
            int choice;
            while (true) {
                try {
                    System.out.println(white+"Please select an option to proceed:"+reset);
                    System.out.println("1: View GPA of any other registered course");
                    System.out.println("2: Exit to menu");
                    choice = input.nextInt();
                    break;
                } catch (Exception e) {
                    System.out.println(red+"ERROR!");
                    System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                    input.nextLine();

                }
            }
            if(choice==1){
                calculateindividualGPA(s);
            }
            else if(choice!=2){
                System.out.println(red+"ERROR! Invalid option chosen.");
                System.out.println("Exiting to menu"+reset);
            }
        }
    }
    public void calculatecumulatieGPA(Student s){
        System.out.println(bgblack+white+" Calculate Cumulative GPA "+bgreset+reset);
        System.out.println(" ");
        float totalmarks = 0;
        for(int i=0;i<s.enrolledcourses.size();i++){
            float marks = coursemarks(s, i);
            totalmarks = totalmarks + marks;
        }
        totalmarks=totalmarks/4;
        float gpa = courseGPA(totalmarks);
        System.out.println(green+"Your cumulative GPA is: "+gpa+green);
    }
    public float returncumulativeGPA(Student s){
        float totalmarks = 0;
        for(int i=0;i<s.enrolledcourses.size();i++){
            float marks = coursemarks(s, i);
            totalmarks = totalmarks + marks;
        }
        totalmarks=totalmarks/4;
        float gpa = courseGPA(totalmarks);
        return gpa;
    }
    public void calculatefeestrucutre(Student s, int percreditfee){
        System.out.println(bgblack+white+" Calculate Fee Structure "+bgreset+reset);
        System.out.println(" ");
        int totalcredits = 0;
        for(int i=0;i<s.enrolledcourses.size();i++){
            totalcredits = totalcredits + s.enrolledcourses.get(i).credithours;
        }
        int fee = percreditfee*totalcredits;
        System.out.println(white+"Displaying Fee Structure"+reset);
        System.out.println("Registered Credits: "+totalcredits);
        System.out.println("Fee per credit hour: "+percreditfee);
        System.out.println("--------------------------------");
        System.out.println("Registered credits fee: Rs"+fee);
        System.out.println("Additional charges: Rs 2000");
        System.out.println("Scholarship (if applicable): Rs"+scholarship);
        fee = fee + 2000 - scholarship;
        System.out.println(white+"Total: Rs"+fee+white);
    }
}
class Teacher extends User{
    final String reset = "\u001B[0m";
    final String red = "\u001B[31m";
    final String green = "\u001B[32m";
    final String white = "\u001B[97m";
    final String bgreset = "\u001B[49m";
    final String bgblack = "\u001B[100m";
    int yearofjoining;
    String position;
    ArrayList<CourseMarks> teachingcourses = new ArrayList<>();
    Scanner input = new Scanner(System.in);
    public Teacher(){

    }
    public Teacher(String n, int a, String add, String id, String mail, int join, String pos){
        name = n;
        age = a;
        address = add;
        ID = id;
        email = mail;
        yearofjoining = join;
        position = pos;
    }
    public void setTeacherInformation(String filename, Teacher t){
        filename = filename+".txt";
        File file = new File(filename);
        try {
            Scanner scanner = new Scanner(file);
            t.ID = scanner.nextLine();
            t.name = scanner.nextLine();
            t.age = Integer.parseInt(scanner.
                    nextLine());
            t.address = scanner.nextLine();
            t.email = scanner.nextLine();
            t.yearofjoining = Integer.parseInt(scanner.nextLine());
            t.position = scanner.nextLine();
            scanner.close();
        }
        catch (FileNotFoundException e){
            System.out.println(red+"An unexpected error occurred. Please try again."+reset);
        }
    }
    public void updatecourseattendance(Teacher t, int index){
        int d = 5;
        System.out.println(white+"Attendance list for: "+d+" February 2024 for "+t.teachingcourses.get(index).coursename+reset);
        System.out.println(" ");
        while (true) {
            try {
                System.out.println("Please enter P for Present, A for Absent, or L for Late for each registered student.");
                for(int i=0;i<t.teachingcourses.get(index).enrolledstudents.size();i++){
                    System.out.println(t.teachingcourses.get(index).enrolledstudents.get(i).ID+" "+t.teachingcourses.get(index).enrolledstudents.get(i).name);
                    char attendance = input.next().charAt(0);
                    if (t.teachingcourses.get(index).attendance == null) {
                        t.teachingcourses.get(index).attendance = new char[t.teachingcourses.get(index).enrolledstudents.size()];
                    }
                    t.teachingcourses.get(index).attendance[i] = attendance;
                }
                break;
            } catch (Exception e) {
                System.out.println(red+"ERROR!");
                System.out.println("Incorrect input entered! Please choose a valid option."+reset);
                input.nextLine();

            }
        }

        System.out.println(" ");
        System.out.println(green+"Attendance has been updated successfully!"+reset);
    }

    public void UpdateAttendance(Teacher t){
        System.out.println(bgblack+white+" Update Attendance "+bgreset+reset);
        System.out.println(" ");
        int option;
        while (true) {

            try {
                System.out.println(white+"Select the course you want to update attendance for: "+reset);
                for(int i=0;i<t.teachingcourses.size();i++){
                    System.out.println(i+1+": "+t.teachingcourses.get(i).coursecode+" "+t.teachingcourses.get(i).coursename);
                }
                System.out.println(" ");
                option = input.nextInt();
                System.out.println(" ");
                break;
            } catch (Exception e) {
                System.out.println(red+"ERROR!");
                System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                input.nextLine();

            }
        }
        option--;
        if(option<0||option>t.teachingcourses.size()-1){
            System.out.println(red+"ERROR!");
            System.out.println("Invalid option entered. Please try again."+reset);
            UpdateAttendance(t);
        }
        else{
            updatecourseattendance(t, option);
            System.out.println(" ");
        }
    }
    public void assigncoursemarks(Teacher t, int index){
        System.out.println(white+"Please select the category you want to assign marks for:"+reset);
        System.out.println("1: Mid-Terms");
        System.out.println("2: Finals");
        System.out.println(" ");
        int option = input.nextInt();
        float marks=0;
        if(option==1){
            while (true) {
                try {
                    System.out.println(white+"Enter Mid-Term marks for the following students."+reset);
                    System.out.println("Marks must fall within the range of 0 - 30");
                    for(int i=0;i<t.teachingcourses.get(index).enrolledstudents.size();i++){
                        System.out.println(t.teachingcourses.get(index).enrolledstudents.get(i).ID+" "+t.teachingcourses.get(index).enrolledstudents.get(i).name);
                        marks = input.nextFloat();
                    }
                    break;
                } catch (Exception e) {
                    System.out.println(red+"ERROR!");
                    System.out.println("Incorrect input entered! Please choose a valid option."+reset);
                    input.nextLine();

                }
                if(marks<0||marks>30){
                    System.out.println(red+"ERROR!");
                    System.out.println("Marks entered must be within the range of 0 - 30. Please try again"+reset);
                    assigncoursemarks(t, index);
                }
            }
            System.out.println(" ");
            System.out.println(green+"Mid-Term marks have been updated successfully."+reset);
        }
        else if(option==2){
            System.out.println(white+"Enter Final Exam marks for the following students:"+reset);
            System.out.println("Marks must fall within the range of 0 - 50");
            for(int i=0;i<t.teachingcourses.get(index).enrolledstudents.size();i++){
                System.out.println(t.teachingcourses.get(index).enrolledstudents.get(i).ID+" "+t.teachingcourses.get(index).enrolledstudents.get(i).name);
                marks = input.nextFloat();
                if(marks<0||marks>50){
                    System.out.println(red+"ERROR!");
                    System.out.println("Marks entered must be within the range of 0 - 50. Please try again"+reset);
                    assigncoursemarks(t, index);
                }
            }
            System.out.println(" ");
            System.out.println(green+"Final marks have been updated successfully."+reset);
        }
        else{
            System.out.println(red+"ERROR!");
            System.out.println("Invalid option chosen. Please try again."+reset);
            assigncoursemarks(t, index);
        }
        System.out.println(" ");
    }
    public void UpdateMarks(Teacher t){
        System.out.println(bgblack+white+" Update Marks "+reset+bgreset);
        System.out.println(" ");
        int option;
        while (true) {
            try {
                System.out.println(white+"Select the course you want to update attendance for: "+reset);
                for(int i=0;i<t.teachingcourses.size();i++){
                    System.out.println(i+1+": "+t.teachingcourses.get(i).coursecode+" "+t.teachingcourses.get(i).coursename);
                }
                option = input.nextInt();
                break;
            } catch (Exception e) {
                System.out.println(red+"ERROR!");
                System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                input.nextLine();

            }
        }

        System.out.println(" ");
        option--;
        if(option<0||option>t.teachingcourses.size()-1){
            System.out.println(red+"ERROR!");
            System.out.println("Invalid option entered. Please try again."+reset);
            UpdateMarks(t);
        }
        else{
            assigncoursemarks(t, option);
        }
    }
    public void printCourseDetails(Teacher t, int index){
        System.out.println(white+"Course Details are as follows: "+reset);
        System.out.println(" ");
        System.out.println(white+"Course Code: "+reset+t.teachingcourses.get(index).coursecode);
        System.out.println(white+"Course Name: "+reset+t.teachingcourses.get(index).coursename);
        System.out.println(white+"Course Type: "+reset+t.teachingcourses.get(index).coursetype);
        System.out.println(white+"Course Category: "+reset+t.teachingcourses.get(index).coursecategory);
        System.out.println(white+"Credit Hours: "+reset+t.teachingcourses.get(index).credithours);
        System.out.println(white+"Taught By: "+reset+t.teachingcourses.get(index).taughtby);
        System.out.println(white+"Students Enrolled: "+reset+t.teachingcourses.get(index).enrolledstudents.size());
        System.out.println(" ");
    }
    public void ViewCourseDetails(Teacher t){
        System.out.println(bgblack+white+" View Course Details "+reset+bgreset);
        System.out.println(" ");
        int option;
        while (true) {
            try {
                System.out.println(white+"Select the course you want to view details for: "+reset);
                for(int i=0;i<t.teachingcourses.size();i++){
                    System.out.println(i+1+": "+t.teachingcourses.get(i).coursecode+" "+t.teachingcourses.get(i).coursename);
                }
                option = input.nextInt();
                break;
            } catch (Exception e) {
                System.out.println(red+"ERROR!");
                System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                input.nextLine();

            }
        }
        option--;
        if(option<0||option>t.teachingcourses.size()-1){
            System.out.println(red+"ERROR!");
            System.out.println("Invalid option entered. Please try again."+reset);
            ViewCourseDetails(t);
        }
        else{
            printCourseDetails(t, option);
            System.out.println(" ");
            int opt;
            while (true) {
                try {
                    System.out.println(white+"Please select an option to proceed:"+reset);
                    System.out.println("1: View marks of any other registered course");
                    System.out.println("2: Exit to menu");
                    opt = input.nextInt();
                    break;
                } catch (Exception e) {
                    System.out.println(red+"ERROR!");
                    System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                    input.nextLine();

                }
            }
            System.out.println(" ");
            opt--;
            if(opt<0||opt>1){
                System.out.println(red+"ERROR!");
                System.out.println("Invalid option chosen. Exiting to Menu"+reset);
            }
            if(opt==0){
                ViewCourseDetails(t);
                System.out.println(" ");
            }
        }
    }
    public void marksdetails(Teacher t, int index){
        float max = 0.0F;
        float min = 100.0F;
        float avg = 0.0F;
        for(int i=0;i<t.teachingcourses.get(index).enrolledstudents.size();i++){
            float total = t.teachingcourses.get(index).enrolledstudents.get(i).enrolledcourses.get(i).assignments+t.teachingcourses.get(index).enrolledstudents.get(i).enrolledcourses.get(i).quizzes+t.teachingcourses.get(index).enrolledstudents.get(i).enrolledcourses.get(i).midterms+t.teachingcourses.get(index).enrolledstudents.get(i).enrolledcourses.get(i).finals;
            avg = avg + total;
            if(total>max){
                max = total;
            }
            if(total<min){
                min = total;
            }
        }
        avg = avg / t.teachingcourses.get(index).enrolledstudents.size();
        System.out.println(white+"Highest Marks: "+reset+max);
        System.out.println(white+"Lowest Marks: "+reset+min);
        System.out.println(white+"Class Average: "+reset+avg);
        System.out.println(" ");
    }
    public void viewsectiondetails(Teacher t, int index){
        System.out.println(white+"Section Details for "+t.teachingcourses.get(index).coursecode+" "+t.teachingcourses.get(index).coursename+reset);
        System.out.println(" ");
        System.out.println(white+"Number of students enrolled: "+reset+t.teachingcourses.get(index).enrolledstudents.size());
        System.out.println(white+"Details of students enrolled: "+reset);
        for(int i=0;i<t.teachingcourses.get(index).enrolledstudents.size();i++){
            System.out.println(i+1+". "+t.teachingcourses.get(index).enrolledstudents.get(i).ID+" "+t.teachingcourses.get(index).enrolledstudents.get(i).name);
        }
        System.out.println(" ");
        System.out.println(white+"Printing Section Marks Details: "+reset);
        marksdetails(t, index);
    }
    public void PrintSectionDetails(Teacher t){
        System.out.println(bgblack+white+" Print Section Details "+reset+bgreset);
        int option;
        while (true) {
            try {
                System.out.println(white+"Select the section you want to view details for: "+reset);
                for(int i=0;i<t.teachingcourses.size();i++){
                    System.out.println(i+1+": "+t.teachingcourses.get(i).coursecode+" "+t.teachingcourses.get(i).coursename);
                }
                option = input.nextInt();
                break;
            } catch (Exception e) {
                System.out.println(red+"ERROR!");
                System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                input.nextLine();

            }
        }

        option--;
        if(option<0||option>t.teachingcourses.size()-1){
            System.out.println(red+"ERROR!");
            System.out.println("Invalid option entered. Please try again."+reset);
            PrintSectionDetails(t);
        }
        else{
            viewsectiondetails(t, option);
            System.out.println(" ");
            System.out.println(white+"Please select an option to proceed: "+reset);
            System.out.println("1: View details for any other section");
            System.out.println("2: Exit to Menu");
            int opt = input.nextInt();
            opt--;
            if(opt<0||opt>1){
                System.out.println(red+"ERROR!");
                System.out.println("Invalid option chosen. Exiting to Menu"+reset);
            }
            if(opt==0){
                PrintSectionDetails(t);
                System.out.println(" ");
            }
        }
    }
    public void ViewAllTeachingCourses(Teacher t){
        System.out.println(bgblack+white+" View All Teaching Courses "+reset+bgreset);
        System.out.println(" ");
        System.out.println("You are currently teaching:");
        for(int i=0;i<t.teachingcourses.size();i++){
            System.out.println(i+1+". "+t.teachingcourses.get(i).coursecode+" "+t.teachingcourses.get(i).coursename);
        }
        System.out.println(" ");
    }
}
class Administrator extends User{
    final String reset = "\u001B[0m";
    final String red = "\u001B[31m";
    final String green = "\u001B[32m";
    final String white = "\u001B[97m";
    final String bgreset = "\u001B[49m";
    final String bgblack = "\u001B[100m";
    Scanner input = new Scanner(System.in);
    public void setAdministratorInformation(
            String filename, Administrator a){

        filename = filename+".txt";
        File file = new File(filename);
        try {
            Scanner scanner = new Scanner(file);
            a.ID = scanner.nextLine();
            a.name = scanner.nextLine();
            a.age = Integer.parseInt(scanner.
                    nextLine());
            a.address = scanner.nextLine();
            a.email = scanner.nextLine();
            scanner.close();
        }
        catch (FileNotFoundException e){
            System.out.println(red+"An unexpected error occurred. Please try again."+reset);
        }
    }
    public boolean ManageRegistrationPeriod(boolean current){
        System.out.println(bgblack+white+" Manage Registration Period "+reset+bgreset);
        System.out.println(" ");
        if(current){
            current = false;
            System.out.println(green+"Registration period status has been changed to inactive successfully"+reset);
        }
        else{
            current = true;
            System.out.println(green+"Registration period has been changed to active successfully"+reset);
        }
        System.out.println(" ");
        return current;
    }
    public void StudentDetails(ArrayList<Student> allstudents, int index){
        System.out.println(white+"Printing Student Profile: "+reset);
        System.out.println(" ");
        System.out.println(white+"ID: "+reset+allstudents.get(index).ID);
        System.out.println(white+"Name: "+reset+allstudents.get(index).name);
        System.out.println(white+"Batch: "+reset+allstudents.get(index).batch);
        System.out.println(white+"Age: "+reset+allstudents.get(index).age);
        System.out.println(white+"Address: "+reset+allstudents.get(index).address);
        System.out.println(white+"Email: "+reset+allstudents.get(index).email);
        System.out.println(white+"Enrolled Courses: "+reset);
        for(int i=0;i<allstudents.get(index).enrolledcourses.size();i++){
            System.out.println(i+1+". "+allstudents.get(index).enrolledcourses.get(i).coursecode+" "+allstudents.get(index).enrolledcourses.get(i).coursename);
        }
        System.out.println(" ");
    }
    public void ViewStudentProfile(ArrayList<Student> allstudents){
        System.out.println(bgblack+white+" View Student Profile "+bgreset+reset);
        System.out.println(" ");
        int option;
        while (true) {
            try {
                System.out.println("Enter the Student ID you want to view profile for: ");
                for(int i=0;i<allstudents.size();i++){
                    System.out.println(i+1+". "+allstudents.get(i).ID+" "+allstudents.get(i).name);
                }
                option = input.nextInt();
                break;
            } catch (Exception e) {
                System.out.println(red+"ERROR!");
                System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                input.nextLine();

            }
        }

        option--;
        if(option<0||option> allstudents.size()-1){
            System.out.println(red+"ERROR!");
            System.out.println("Please enter a valid option."+reset);
            ViewStudentProfile(allstudents);
        }
        else{
            StudentDetails(allstudents, option);
            int opt;
            while (true) {
                try {
                    System.out.println(white+"Please select an option to proceed: "+reset);
                    System.out.println("1: View any other Student Profile");
                    System.out.println("2: Exit to Menu");
                    opt = input.nextInt();
                    break;
                } catch (Exception e) {
                    System.out.println(red+"ERROR!");
                    System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                    input.nextLine();

                }
            }

            System.out.println(" ");
            opt--;
            if(opt<0||opt>1){
                System.out.println(red+"ERROR!");
                System.out.println("Invalid option chosen. Exiting to Menu"+reset);
            }
            if(opt==0){
                ViewStudentProfile(allstudents);
            }
        }
    }
    public void TeacherDetails(ArrayList<Teacher> allteachers, int index){
        System.out.println(white+"Printing Teacher Profile: "+reset);
        System.out.println(" ");
        System.out.println(white+"ID: "+reset+allteachers.get(index).ID);
        System.out.println(white+"Name: "+reset+allteachers.get(index).name);
        System.out.println(white+"Age: "+reset+allteachers.get(index).age);
        System.out.println(white+"Address: "+reset+allteachers.get(index).address);
        System.out.println(white+"Email: "+reset+allteachers.get(index).email);
        System.out.println(white+"Address: "+reset+allteachers.get(index).address);
        System.out.println(white+"Year of Joining: "+reset+allteachers.get(index).yearofjoining);
        System.out.println(white+"Position: "+reset+allteachers.get(index).position);
        System.out.println(" ");
        System.out.println(white+"Teaching Courses: "+reset);
        for(int i=0;i<allteachers.get(index).teachingcourses.size();i++){
            System.out.println(i+1+": "+allteachers.get(index).teachingcourses.get(i).coursecode+" "+allteachers.get(index).teachingcourses.get(i).coursename);
        }
        System.out.println(" ");
    }
    public void ViewTeacherProfile(ArrayList<Teacher> allteachers){
        System.out.println(bgblack+white+" View Teacher Profile "+reset+bgreset);
        System.out.println(" ");
        int option;
        while (true) {
            try {
                System.out.println("Enter the Student ID you want to view profile for: ");
                for(int i=0;i<allteachers.size();i++){
                    System.out.println(i+1+". "+allteachers.get(i).ID+" "+allteachers.get(i).name);
                }
                option = input.nextInt();
                break;
            } catch (Exception e) {
                System.out.println(red+"ERROR!");
                System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                input.nextLine();

            }
        }
        option--;
        if(option<0||option> allteachers.size()-1){
            System.out.println(red+"ERROR!");
            System.out.println("Please enter a valid option."+reset);
            ViewTeacherProfile(allteachers);
        }
        else{
            TeacherDetails(allteachers, option);
            System.out.println(" ");
            int opt;
            while (true) {
                try {
                    System.out.println(white+"Please select an option to proceed: "+reset);
                    System.out.println("1: View any other Student Profile");
                    System.out.println("2: Exit to Menu");
                    opt = input.nextInt();
                    break;
                } catch (Exception e) {
                    System.out.println(red+"ERROR!");
                    System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                    input.nextLine();

                }
            }
            System.out.println(" ");
            opt--;
            if(opt<0||opt>1){
                System.out.println(red+"ERROR!");
                System.out.println("Invalid option chosen. Exiting to Menu"+reset);
            }
            if(opt==0){
                ViewTeacherProfile(allteachers);
            }
        }
    }
}
class FinancialAdministrator extends Administrator{
    final String reset = "\u001B[0m";
    final String red = "\u001B[31m";
    final String green = "\u001B[32m";
    final String white = "\u001B[97m";
    final String bgreset = "\u001B[49m";
    final String bgblack = "\u001B[100m";
    Scanner input = new Scanner(System.in);
    public void setFinancialAdministratorInformation(String filename, FinancialAdministrator f){
        filename = filename+".txt";
        File file = new File(filename);
        try {
            Scanner scanner = new Scanner(file);
            f.ID = scanner.nextLine();
            f.name = scanner.nextLine();
            f.age = Integer.parseInt(scanner.
                    nextLine());
            f.address = scanner.nextLine();
            f.email = scanner.nextLine();
            scanner.close();
        }
        catch (FileNotFoundException e){
            System.out.println(red+"An unexpected error occurred. Please try again."+reset);
        }
    }
    public int SetPerCreditHourFee(int current){
        System.out.println(white+bgreset+" Set Per Credit Hour Fee "+reset+bgreset);
        System.out.println(" ");
        System.out.println("Current credit hour fee is set as: Rs"+current);
        System.out.println("Enter the new amount to set the per credit hour fee:");
        int newfee = input.nextInt();
        if(newfee<0){
            System.out.println(red+"ERROR!");
            System.out.println("Fee can not be less than 0. Please try again."+reset);
            SetPerCreditHourFee(current);
        }
        else{
            System.out.println(green+"Credit Hour Fee has been updated successfully!"+reset);
            System.out.println(" ");
        }
        return newfee;
    }
    public void AssignScholarship(ArrayList<Student> allstudents){
        System.out.println(bgblack+white+" Assign Scholarships "+reset+bgreset);
        System.out.println(" ");
        System.out.println("Printing students eligible for Scholarships");
        int count = 1;
        ArrayList<Student> eligiblestudents = new ArrayList<>();
        for(int i=0;i< allstudents.size();i++){
            float gpa = allstudents.get(i).returncumulativeGPA(allstudents.get(i));
            if(gpa>3.5F){
                System.out.println(count+". "+allstudents.get(i).ID+" "+allstudents.get(i).name);
                eligiblestudents.add(allstudents.get(i));
            }
        }
        int amount;
        while (true) {
            try {
                System.out.println("Enter amount of scholarship to assign: ");
                amount = input.nextInt();
                break;
            } catch (Exception e) {
                System.out.println(red+"ERROR!");
                System.out.println("Scholarship amount can not be less than 0. Please try again. "+reset);
                input.nextLine();

            }
        }
        if(amount<0){
            System.out.println(red+"ERROR!");
            System.out.println("Scholarship amount can not be less than 0. Please try again. "+reset);
            AssignScholarship(allstudents);
            System.out.println(" ");
        }
        for(int i=0;i<eligiblestudents.size();i++){
            eligiblestudents.get(i).scholarship = amount;
        }
        if(eligiblestudents.size()==0){
            System.out.println(red+"No students to assign scholarships for"+reset);
        }
        System.out.println(green+"Scholarships have been successfully assigned!"+reset);
    }
}
class Course{
    String coursecode;
    String coursename;
    String coursecategory;
    String coursetype;
    String taughtby;
    int credithours;
    char[] attendance = new char[10];
    public Course(String code, String name, String category, String type, Teacher teacher){
        coursecode = code;
        coursename = name;
        coursecategory = category;
        coursetype = type;
        taughtby = teacher.name;
    }

    public Course() {

    }
}
class CourseMarks extends Course{
    float midterms;
    float assignments;
    float quizzes;
    float finals;
    ArrayList<Student> enrolledstudents = new ArrayList<>();
    public CourseMarks(String code, String name, String category, String type, Teacher teacher, int ch) {
        super(code, name, category, type, teacher);
        credithours = ch;
    }
    public CourseMarks(){
        super();

    }
}
public class StudentManagementSystem {
    static final String reset = "\u001B[0m";
    final String red = "\u001B[31m";
    static final String green = "\u001B[32m";
    static final String white = "\u001B[97m";
    static final String bgreset = "\u001B[49m";
    static final String bgblack = "\u001B[100m";
    Scanner input = new Scanner(System.in);
    static ArrayList<CourseMarks> allcourses = new ArrayList<>();
    public int userlogin(){
        boolean correct = false;
        int option;
        while (true) {
            try {
                System.out.println(white+"Please choose your user category to Log-In, or to Exit:"+reset);
                System.out.println("1: Student");
                System.out.println("2: Teacher");
                System.out.println("3: Administrator");
                System.out.println("4: Exit");
                option = input.nextInt();
                System.out.println(" ");
                break;
            } catch (Exception e) {
                //userlogin();
                System.out.println(red+"ERROR!");
                System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                input.nextLine();

            }
        }
        System.out.println(" ");
        if(option==1 || option==2 || option==3 || option==4){
            correct = true;
        }
        if(!correct){
            System.out.println(red+"ERROR!");
            System.out.println("Incorrect option entered! Please choose a valid option."+reset);
            userlogin();
        }
        return option;
    }
    public String authenticationfilename(int option){
        if(option == 1){
            return "StudentAuthentication.txt";
        }
        else if(option == 2){
            return "TeacherAuthentication.txt";
        }
        else{
            return "AdministrationAuthentication.txt";
        }
    }
    public String userauthentication(String filename){
        String userID = " ";
        String password = " ";
        try{
            File file = new File(filename);


            while (true){
                Scanner scanner = new Scanner(file);
                input.reset();
                boolean authenticated = false;
                System.out.println(white+"Enter your Log-In ID:"+reset);
                userID = input.next();
                System.out.println(white+"Enter your password:"+reset);
                password = input.next();
                System.out.println(" ");
                //System.out.println(userID+" "+password);
                while (!authenticated && scanner.hasNextLine()){
                    String line = scanner.nextLine();
                    String[] parts = line.split(" ");
                    String expectedID = parts[0];
                    String expectedpassword = parts[1];
                    if(expectedID.equals(userID) && expectedpassword.equals(password)){
                        authenticated = true;
                        System.out.println(green+"Successful Authentication!"+reset);
                        System.out.println(" ");
                        break;
                    }
                    //input.nextLine();
                }
                if(!authenticated){
                    System.out.println(red+"ERROR!");
                    System.out.println("Incorrect ID or password entered. Please try again."+reset);
                    userlogin();
                }
                else{
                    //userlogin();
                    break;
                }
            }
        }
        catch (FileNotFoundException e){
            userlogin();
            System.out.println(red+"An unexpected error occurred. Please try again."+reset);
            e.printStackTrace();
        }
        return userID;
    }
    public int StudentMenu(){
        boolean correct = false;
        int option2;
        while (true) {
            try {
                System.out.println(white+"Please select an option to proceed:"+reset);
                System.out.println("1: View Registered Courses");
                System.out.println("2: Register Courses");
                System.out.println("3: View Attendance");
                System.out.println("4: View Marks");
                System.out.println("5: Calculate Individual GPA");
                System.out.println("6: Calculate Cumulative GPA");
                System.out.println("7: View Fee Structure");
                System.out.println("8: Log-Out");
                System.out.println("9: Exit");
                option2 = input.nextInt();
                System.out.println(" ");
                break;
            } catch (Exception e) {
                System.out.println(red+"ERROR!");
                System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                input.nextLine();

            }
        }

        if(option2==1 || option2==2 || option2==3 || option2==4 || option2==5 || option2==6 || option2==7 || option2==8 || option2==9){
            correct = true;
        }
        if(!correct){
            System.out.println(red+"ERROR!");
            System.out.println("Incorrect option entered! Please choose a valid option."+reset);
            StudentMenu();
        }
        return option2;
    }
    public int TeacherMenu(){
        boolean correct = false;
        int option2;
        while (true) {
            try {
                System.out.println(white+"Please select an option to proceed:"+reset);
                System.out.println("1: Update Attendance");
                System.out.println("2: Update Marks");
                System.out.println("3: View Course Details");
                System.out.println("4: View Section Details");
                System.out.println("5: View all Courses Teaching");
                System.out.println("6: Log-Out");
                System.out.println("7: Exit");
                option2 = input.nextInt();
                break;
            } catch (Exception e) {
                System.out.println(red+"ERROR!");
                System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                input.nextLine();

            }
        }
        System.out.println(" ");
        if(option2==1 || option2==2 || option2==3 || option2==4 || option2==5 || option2==6 || option2==7){
            correct = true;
        }
        if(!correct){
            System.out.println(red+"ERROR!");
            System.out.println("Incorrect option entered! Please choose a valid option."+reset);
            TeacherMenu();
        }
        return option2;
    }
    public int AdministratorMenu(){
        boolean correct = false;
        int option2;
        while (true) {
            try {
                System.out.println(white+"Please select an option to proceed:"+reset);
                System.out.println("1: View Student Profile");
                System.out.println("2: View Teacher Profile");
                System.out.println("3: Add Course");
                System.out.println("4: Open Course Registration Period");
                System.out.println("5: Log-Out");
                System.out.println("6: Exit");
                option2 = input.nextInt();
                break;
            } catch (Exception e) {
                System.out.println(red+"ERROR!");
                System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                input.nextLine();

            }
        }

        System.out.println(" ");
        if(option2==1 || option2==2 || option2==3 || option2==4 || option2==5 || option2==6){
            correct = true;
        }
        if(!correct){
            System.out.println(red+"ERROR!");
            System.out.println("Incorrect option entered! Please choose a valid option."+reset);
            AdministratorMenu();
        }
        return option2;
    }
    public int FinancialAdministratorMenu(){
        boolean correct = false;
        int option2;
        while (true) {
            try {
                System.out.println(white+"Please select an option to proceed:"+reset);
                System.out.println("1: Set Per-Credit Hour Fee");
                System.out.println("2: Assign Scholarships");
                System.out.println("3: Log-Out");
                System.out.println("4: Exit");
                option2 = input.nextInt();
                break;
            } catch (Exception e) {
                System.out.println(red+"ERROR!");
                System.out.println("Incorrect option entered! Please choose a valid option."+reset);
                input.nextLine();

            }
        }

        System.out.println(" ");
        if(option2==1 || option2==2 || option2==3 || option2==4){
            correct = true;
        }
        if(!correct){
            System.out.println(red+"ERROR!"+reset);
            System.out.println(red+"Incorrect option entered! Please choose a valid option."+reset);
            FinancialAdministratorMenu();
        }
        return option2;
    }
    public void enrollcourse(Student s, CourseMarks c){
        s.enrolledcourses.add(c);
        c.enrolledstudents.add(s);
    }
    static boolean registrationperiod = true;
    public static void main(String[] args) {
        StudentManagementSystem object = new StudentManagementSystem();
        Scanner input = new Scanner(System.in);
        //initializing data
        int percredithourfee = 7500;
        Student s1 = new Student("S01", "Rameen Rafiq", 20, "27th Street, Karachi", "rameenrafiq@nu.edu.pk", 2022);
        Student s2 = new Student("S02", "Maham Farooqi", 21, "15th Street, Karachi", "mahamfarooqi@nu.edu.pk", 2022);
        Student s3 = new Student("S03", "Faiza Khan", 21, "25th Street, Karachi", "faizakhan@nu.edu.pk", 2022);
        Teacher t1 = new Teacher("Rubab Jaffar", 30, "10th Street, Karachi", "T01", "rubabjaffar@nu.edu.pk", 2020, "Professor");
        Teacher t2 = new Teacher("Zarnain Maryam Awan", 25, "12th Street, Karachi", "T02", "zarnainmaryamawan@nu.edu.pk", 2024, "Lecturer");
        CourseMarks c1 = new CourseMarks("CS2001", "Data Structures", "Programming", "Theory", t1, 3);
        CourseMarks c2 = new CourseMarks("CL2001", "Data Structures Lab", "Programming", "Lab", t2, 1);
        CourseMarks c3 = new CourseMarks("SE2005", "Human Computer Interaction", "Non-Programming", "Theory", t1, 3);
        CourseMarks c4 = new CourseMarks("MG1006", "Principles of Economics", "Management", "Theory", t2, 3);
        allcourses.add(c1);
        allcourses.add(c2);
        allcourses.add(c3);
        allcourses.add(c4);
        ArrayList<Student> allstudents = new ArrayList<>();
        allstudents.add(s1);
        allstudents.add(s2);
        allstudents.add(s3);
        ArrayList<Teacher> allteachers = new ArrayList<>();
        allteachers.add(t1);
        allteachers.add(t2);
        t1.teachingcourses.add(c1);
        t1.teachingcourses.add(c3);
        t2.teachingcourses.add(c2);
        t2.teachingcourses.add(c4);
        object.enrollcourse(s1, c1);
        object.enrollcourse(s1, c2);
        object.enrollcourse(s1, c3);
        object.enrollcourse(s1, c4);
        object.enrollcourse(s2, c1);
        object.enrollcourse(s2, c2);
        object.enrollcourse(s3, c3);
        object.enrollcourse(s3, c4);
        s1.enrolledcourses.get(0).attendance[0] = 'P';
        s1.enrolledcourses.get(0).attendance[1] = 'P';
        s1.enrolledcourses.get(0).attendance[2] = 'P';
        s1.enrolledcourses.get(0).attendance[3] = 'A';
        s1.enrolledcourses.get(0).assignments = 4;
        s1.enrolledcourses.get(0).quizzes = 3.5F;
        s1.enrolledcourses.get(0).midterms = 17.5F;
        s1.enrolledcourses.get(0).finals = 35.9F;
        s1.enrolledcourses.get(1).attendance[0] = 'P';
        s1.enrolledcourses.get(1).attendance[1] = 'P';
        s1.enrolledcourses.get(1).attendance[2] = 'P';
        s1.enrolledcourses.get(1).attendance[3] = 'P';
        s1.enrolledcourses.get(1).assignments = 8;
        s1.enrolledcourses.get(1).quizzes = 4;
        s1.enrolledcourses.get(1).midterms = 15.5F;
        s1.enrolledcourses.get(1).finals = 34.0F;
        s1.enrolledcourses.get(2).attendance[0] = 'P';
        s1.enrolledcourses.get(2).attendance[1] = 'A';
        s1.enrolledcourses.get(2).attendance[2] = 'L';
        s1.enrolledcourses.get(2).attendance[3] = 'P';
        s1.enrolledcourses.get(2).assignments = 5;
        s1.enrolledcourses.get(2).quizzes = 4;
        s1.enrolledcourses.get(2).midterms = 19.5F;
        s1.enrolledcourses.get(2).finals = 39.9F;
        s1.enrolledcourses.get(3).attendance[0] = 'P';
        s1.enrolledcourses.get(3).attendance[1] = 'P';
        s1.enrolledcourses.get(3).attendance[2] = 'P';
        s1.enrolledcourses.get(3).attendance[3] = 'P';
        s1.enrolledcourses.get(3).assignments = 4.5F;
        s1.enrolledcourses.get(3).quizzes = 5.25F;
        s1.enrolledcourses.get(3).midterms = 17.5F;
        s1.enrolledcourses.get(3).finals = 25.9F;
        s2.enrolledcourses.get(0).attendance[0] = 'A';
        s2.enrolledcourses.get(0).attendance[1] = 'P';
        s2.enrolledcourses.get(0).attendance[2] = 'P';
        s2.enrolledcourses.get(0).attendance[3] = 'A';
        s2.enrolledcourses.get(0).assignments = 5.9F;
        s2.enrolledcourses.get(0).quizzes = 8;
        s2.enrolledcourses.get(1).attendance[0] = 'P';
        s2.enrolledcourses.get(1).attendance[1] = 'P';
        s2.enrolledcourses.get(1).attendance[2] = 'L';
        s2.enrolledcourses.get(1).attendance[3] = 'L';
        s2.enrolledcourses.get(1).assignments = 6;
        s2.enrolledcourses.get(1).quizzes = 4.1F;
        s3.enrolledcourses.get(0).attendance[0] = 'L';
        s3.enrolledcourses.get(0).attendance[1] = 'P';
        s3.enrolledcourses.get(0).attendance[2] = 'P';
        s3.enrolledcourses.get(0).attendance[3] = 'A';
        s3.enrolledcourses.get(0).assignments = 6;
        s3.enrolledcourses.get(0).quizzes = 7;
        s3.enrolledcourses.get(1).attendance[0] = 'P';
        s3.enrolledcourses.get(1).attendance[1] = 'P';
        s3.enrolledcourses.get(1).attendance[2] = 'L';
        s3.enrolledcourses.get(1).attendance[3] = 'A';
        s3.enrolledcourses.get(1).assignments = 5.3F;
        s3.enrolledcourses.get(1).quizzes = 8;
        System.out.println(bgblack+white+" Welcome to Student Management System "+reset+bgreset);
        int option1 = object.userlogin();
        while (option1!=4){
            String filename = object.authenticationfilename(option1);
            String userID = object.userauthentication(filename);
            //the four user categories
            if(userID.charAt(0)=='S'){
                //Student
                Student s = new Student();
                //passing object to load current student's information
                s.setStudentInformation(userID, s);
                int uid=Integer.parseInt(userID.substring(userID.length()-1,userID.length()));
                if(uid==1){
                    s.enrolledcourses=s1.enrolledcourses;
                }
                else if(uid==2){
                    s.enrolledcourses=s2.enrolledcourses;
                }
                else if(uid==3){
                    s.enrolledcourses=s3.enrolledcourses;
                }
                System.out.println(bgblack+white+" Welcome "+s.name+"! "+reset+bgreset);
                System.out.println(" ");
                int option2 = object.StudentMenu();
                while(option2!=8 && option2!=9){
                    //student ID logged in and has chosen method
                    if(option2==1){
                        //view registered courses method
                        System.out.println(" ");
                        s.ViewRegisteredCourses(s);
                        System.out.println(" ");
                        option2 = object.StudentMenu();
                    }
                    if(option2==2){
                        //register course method
                        System.out.println(" ");
                        s.RegisterCourse(s, registrationperiod, allcourses);
                        System.out.println(" ");
                        option2 = object.StudentMenu();
                    }
                    if(option2==3){
                        //view attendance method
                        System.out.println(" ");
                        s.ViewAttendance(s);
                        System.out.println(" ");
                        option2 = object.StudentMenu();
                    }
                    if(option2==4){
                        //view marks method
                        System.out.println(" ");
                        s.ViewMarks(s);
                        System.out.println(" ");
                        option2 = object.StudentMenu();
                    }
                    if(option2==5){
                        //calculate individual GPA method
                        System.out.println(" ");
                        s.calculateindividualGPA(s);
                        System.out.println(" ");
                        option2 = object.StudentMenu();
                    }
                    if(option2==6){
                        //view cumulative GPA method
                        System.out.println(" ");
                        s.calculatecumulatieGPA(s);
                        System.out.println(" ");
                        option2 = object.StudentMenu();
                    }
                    if(option2==7){
                        //view fee structure method
                        System.out.println(" ");
                        s.calculatefeestrucutre(s, percredithourfee);
                        System.out.println(" ");
                        option2 = object.StudentMenu();
                    }
                }
                if(option2==8){
                    System.out.println(" ");
                    System.out.println(green+"You have been successfully logged out!"+reset);
                    System.out.println(" ");
                    //log out
                    option1 = object.userlogin();
                }
                else{
                    //exit system
                    option1 = 4;
                }
            }
            else if(userID.charAt(0)=='T'){
                //Teacher
                Teacher t = new Teacher();
                //passing object to load current teacher's information
                t.setTeacherInformation(userID, t);
                int uid=Integer.parseInt(userID.substring(userID.length()-1,userID.length()));
                if(uid==1){
                    t.teachingcourses=t1.teachingcourses;
                }
                else if(uid==2){
                    t.teachingcourses=t2.teachingcourses;
                }
                System.out.println(bgblack+white+" Welcome "+t.name+"! "+reset+bgreset);
                System.out.println(" ");
                int option2 = object.TeacherMenu();
                while(option2!=6 && option2!=7){
                    //teacher ID logged in and has chosen method
                    if(option2==1){
                        //update attendance method
                        System.out.println(" ");
                        t.UpdateAttendance(t);
                        System.out.println(" ");
                        option2 = object.TeacherMenu();
                    }
                    if(option2==2){
                        //update marks method
                        System.out.println(" ");
                        t.UpdateMarks(t);
                        option2 = object.TeacherMenu();
                        System.out.println(" ");
                    }
                    if(option2==3){
                        //view course details method
                        System.out.println(" ");
                        t.ViewCourseDetails(t);
                        System.out.println(" ");
                        option2 = object.TeacherMenu();
                    }
                    if(option2==4){
                        //view section details method
                        System.out.println(" ");
                        t.PrintSectionDetails(t);
                        System.out.println(" ");
                        option2 = object.TeacherMenu();
                    }
                    if(option2==5){
                        //view all courses teaching method
                        System.out.println(" ");
                        t.ViewAllTeachingCourses(t);
                        System.out.println(" ");
                        option2 = object.TeacherMenu();
                    }
                }
                if(option2==6){
                    //log out
                    System.out.println(" ");
                    System.out.println(green+"You have been successfully logged out!"+reset);
                    System.out.println(" ");
                    option1 = object.userlogin();
                }
                else{
                    //exit system
                    option1 = 4;
                }
            }
            else if(userID.equals("A01")){
                //Administrator
                Administrator a = new Administrator();
                //passing object to load administrator's information
                a.setAdministratorInformation(userID, a);
                System.out.println(bgblack+white+" Welcome "+a.name+"! "+reset+bgreset);
                System.out.println(" ");
                int option2 = object.AdministratorMenu();
                while (option2!=5 && option2!=6){
                    if(option2==1){
                        //view student profile method
                        System.out.println(" ");
                        a.ViewStudentProfile(allstudents);
                        System.out.println(" ");
                        option2 = object.AdministratorMenu();
                    }
                    if(option2==2){
                        //view teacher profile method
                        System.out.println(" ");
                        a.ViewTeacherProfile(allteachers);
                        System.out.println(" ");
                        option2 = object.AdministratorMenu();
                    }
                    if(option2==3){
                        //add course method
                        System.out.println(" ");
                        System.out.println(bgblack+white+" Adding a Course "+reset+bgreset);
                        System.out.println(" ");
                        System.out.println("Enter Course Code: ");
                        String c = input.next();
                        System.out.println("Enter Course Name");
                        String n = input.next();
                        System.out.println("Enter Course Category: ");
                        String cat = input.next();
                        System.out.println("Enter Course Type");
                        String ty = input.next();
                        System.out.println("Enter Course Instructor number from the available Instructors: ");
                        for(int i=0;i<allteachers.size();i++){
                            System.out.println(i+1+": "+allteachers.get(i).name);
                        }
                        int inst = input.nextInt();
                        System.out.println("Enter Course Credit Hours");
                        int ch = input.nextInt();
                        CourseMarks c5 = new CourseMarks(c, n, cat, ty, allteachers.get(inst-1), ch);
                        System.out.println(" ");
                        System.out.println("Course "+white+n+reset+" has been successfully added!");
                        System.out.println(" ");
                        option2 = object.AdministratorMenu();
                    }
                    if(option2==4){
                        //open registration period method
                        System.out.println(" ");
                        boolean status = a.ManageRegistrationPeriod(registrationperiod);
                        registrationperiod = status;
                        System.out.println(" ");
                        option2 = object.AdministratorMenu();
                    }
                }
                if(option2==5){
                    //log out
                    System.out.println(" ");
                    System.out.println(green+"You have been successfully logged out!"+reset);
                    System.out.println(" ");
                    option1 = object.userlogin();
                }
                else{
                    //exit system
                    option1 = 4;
                }
            }
            else if(userID.equals("A02")){
                //Financial Administrator
                FinancialAdministrator f = new FinancialAdministrator();
                //passing object to load financial administrator's information
                f.setFinancialAdministratorInformation(userID, f);
                System.out.println(bgblack+white+" Welcome "+f.name+"! "+reset+bgreset);
                System.out.println(" ");
                int option2 = object.FinancialAdministratorMenu();
                while (option2!=3 && option2!=4){
                    if(option2==1){
                        //set per credit hour method
                        System.out.println(" ");
                        percredithourfee = f.SetPerCreditHourFee(percredithourfee);
                        System.out.println(" ");
                        option2 = object.FinancialAdministratorMenu();
                    }
                    if(option2==2){
                        //assign scholarships method
                        System.out.println(" ");
                        f.AssignScholarship(allstudents);
                        System.out.println(" ");
                        option2 = object.FinancialAdministratorMenu();
                    }
                }
                if(option2==3){
                    //log out
                    System.out.println(" ");
                    System.out.println(green+"You have been successfully logged out!"+reset);
                    System.out.println(" ");
                    option1 = object.userlogin();
                }
                else{
                    //exit system
                    option1 = 4;
                }
            }
        }
        //system exit code
        System.out.println(" ");
        System.out.println(green+"Student Management System has been exited!"+reset);
    }
}