UA Scholarship Application Management System (UASAMS)
>Subsystem: Front End

Team 5 TBD
>Team members: Aidan Gonzalez,

This is our public repository for SFWE 301 Final Project.
This is how we setup the github for Intelliji
https://www.jetbrains.com/help/idea/working-with-git-tutorial.html#github

To setup for testing procedures, create a folder to which to store this project, this folder will be called SOURCE.
It is also important to note that Java version 27 is required to run the JAR file and the application needs to run on windows
1) In your SOURCE folder, copy the folders local_database and backup_database as well as the JAR file final_project.jar
2) With these files, first copy all CSV files from backup_database into local_database.
3) Next, open a terminal within SOURCE and run the following command "java -cp final_project.jar org.example.Database"
4) In a separate terminal also opened in SOURCE, run the following command "java -cp final_project.jar org.example.Client"
5) Proceed with desired test procedures
