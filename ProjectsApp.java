package week11; // Defines the package where this class belongs.

import java.math.BigDecimal; // Imports BigDecimal for precise decimal value
import java.util.List; // Imports List interface for ordered collections.
import java.util.Objects; // Imports utility methods for object comparison.
import java.util.Scanner; // Imports Scanner for user input.
import week11.projects.entity.Project; // Imports the Project entity class.
import week11.projects.exception.DbException; // Imports custom database exception class.
import week11.projects.service.ProjectService; // Imports the service layer for project operations.

/**
 * Main application class that provides a console interface for managing projects.
 */
public class ProjectsApp {
  private Scanner scanner = new Scanner(System.in); // Used to capture user in1put from console.
  private ProjectService projectService = new ProjectService(); // Handles all project database operations.
  private Project curProject; // Stores the currently selected project.

  // List of available menu options for the user.
  private List<String> operations = List.of(
      "1) Add a project",
      "2) List projects",
      "3) Select a project",
      "4) Update project details",
      "5) Delete a project"
  );

  /**
   * Application entry point.
   * @param args Unused command-line arguments.
   */
  public static void main(String[] args) {
    new ProjectsApp().processUserSelections(); // Starts the program and menu loop.
  }

  /**
   * Displays menu options, gets user input, and executes the corresponding task.
   * Repeats until the user exits the program.
   */
  private void processUserSelections() {
    boolean done = false; // Flag to determine when to exit.

    while(!done) { // Keeps looping until user chooses to exit.
      try {
        int selection = getUserSelection(); // Reads user's menu selection.

        // Executes operation based on user input.
        switch(selection) {
          case -1:
            done = exitMenu(); // Exit the menu loop.
            break;
          case 1:
            createProject(); // Create a new project.
            break;
          case 2:
            listProjects(); // Display all existing projects.
            break;
          case 3:
            selectProject(); // Select an existing project.
            break;
          case 4:
            updateProjectDetails(); // Update details of the selected project.
            break;
          case 5:
            deleteProject(); // Delete a project by ID.
            break;
          default:
            System.out.println("\n" + selection + " is not a valid selection. Try again."); // Invalid input message.
            break;
        }
      }
      catch(Exception e) {
        System.out.println("\nError: " + e + " Try again."); // Catch and print any error messages.
      }
    }
  }

  /**
   * Deletes a project based on its ID entered by the user.
   */
  private void deleteProject() {
    listProjects(); // Show available projects before deleting.
    Integer projectId = getIntInput("Enter the ID of the project to delete"); // Get project ID from user.
    projectService.deleteProject(projectId); // Call service to delete the project.
    System.out.println("Project " + projectId + " was deleted successfully."); // Confirm deletion.

    // Unset current project if it was the one deleted.
    if(Objects.nonNull(curProject) && curProject.getProjectId().equals(projectId)) {
      curProject = null;
    }
  }

  /**
   * Updates details of the currently selected project.
   */
  private void updateProjectDetails() {
    if(Objects.isNull(curProject)) { // Check if a project is selected.
      System.out.println("\nPlease select a project.");
      return;
    }

    // Prompt user for updated values, showing current values as defaults.
    String projectName = getStringInput("Enter the project name [" + curProject.getProjectName() + "]");
    BigDecimal estimatedHours = getDecimalInput("Enter the estimated hours [" + curProject.getEstimatedHours() + "]");
    BigDecimal actualHours = getDecimalInput("Enter the actual hours [" + curProject.getActualHours() + "]");
    Integer difficulty = getIntInput("Enter the project difficulty (1-5) [" + curProject.getDifficulty() + "]");
    String notes = getStringInput("Enter the project notes [" + curProject.getNotes() + "]");

    Project project = new Project(); // Create new project object to hold updates.

    // Update fields using user input or keep existing values if blank.
    project.setProjectName(Objects.isNull(projectName) ? curProject.getProjectName() : projectName);
    project.setEstimatedHours(Objects.isNull(estimatedHours) ? curProject.getEstimatedHours() : estimatedHours);
    project.setActualHours(Objects.isNull(actualHours) ? curProject.getActualHours() : actualHours);
    project.setDifficulty(Objects.isNull(difficulty) ? curProject.getDifficulty() : difficulty);
    project.setNotes(Objects.isNull(notes) ? curProject.getNotes() : notes);

    project.setProjectId(curProject.getProjectId()); // Maintain the same project ID.

    projectService.modifyProjectDetails(project); // Save updates through the service layer.

    curProject = projectService.fetchProjectById(curProject.getProjectId()); // Refresh current project data.
  }

  /**
   * Allows user to select an active project for further operations.
   */
  private void selectProject() {
    listProjects(); // Display available projects.
    Integer projectId = getIntInput("Enter a project ID to select a project"); // Prompt user for project ID.

    curProject = null; // Clear any previously selected project.
    curProject = projectService.fetchProjectById(projectId); // Retrieve and set new current project.
  }

  /**
   * Displays all projects stored in the database.
   */
  private void listProjects() {
    List<Project> projects = projectService.fetchAllProjects(); // Retrieve all projects.
    System.out.println("\nProjects:");

    // Print each project's ID and name.
    projects.forEach(project -> System.out
        .println("   " + project.getProjectId() + ": " + project.getProjectName()));
  }

  /**
   * Collects input for a new project and adds it to the database.
   */
  private void createProject() {
    // Gather details for new project.
    String projectName = getStringInput("Enter the project name");
    BigDecimal estimatedHours = getDecimalInput("Enter the estimated hours");
    BigDecimal actualHours = getDecimalInput("Enter the actual hours");
    Integer difficulty = getIntInput("Enter the project difficulty (1-5)");
    String notes = getStringInput("Enter the project notes");

    // Create new project object and set its fields.
    Project project = new Project();
    project.setProjectName(projectName);
    project.setEstimatedHours(estimatedHours);
    project.setActualHours(actualHours);
    project.setDifficulty(difficulty);
    project.setNotes(notes);

    // Add project to database and confirm creation.
    Project dbProject = projectService.addProject(project);
    System.out.println("You have successfully created project: " + dbProject);
  }

  /**
   * Prompts the user for decimal input and returns it as a BigDecimal.
   */
  private BigDecimal getDecimalInput(String prompt) {
    String input = getStringInput(prompt); // Get user input as a string.

    if(Objects.isNull(input)) {
      return null; // Return null if no input is given.
    }

    try {
      return new BigDecimal(input).setScale(2); // Convert input to BigDecimal with two decimal places.
    }
    catch(NumberFormatException e) {
      throw new DbException(input + " is not a valid decimal number."); // Handle invalid decimal input.
    }
  }

  /**
   * Prints exit message and signals the application to stop running.
   */
  private boolean exitMenu() {
    System.out.println("Exiting the menu."); // Inform user program is closing.
    return true; // Return true to end loop in processUserSelections().
  }

  /**
   * Displays the main menu and returns user's selection.
   */
  private int getUserSelection() {
    printOperations(); // Print menu options.
    Integer input = getIntInput("Enter a menu selection"); // Get user input.
    return Objects.isNull(input) ? -1 : input; // Return -1 if blank.
  }

  /**
   * Converts user input into an Integer.
   */
  private Integer getIntInput(String prompt) {
    String input = getStringInput(prompt); // Prompt user and read input.

    if(Objects.isNull(input)) {
      return null; // Return null if no input.
    }

    try {
      return Integer.valueOf(input); // Convert string to integer.
    }
    catch(NumberFormatException e) {
      throw new DbException(input + " is not a valid number."); // Handle invalid integer input.
    }
  }

  /**
   * Reads and returns user input as a trimmed string.
   */
  private String getStringInput(String prompt) {
    System.out.print(prompt + ": "); // Display prompt message.
    String input = scanner.nextLine(); // Read input line.
    return input.isBlank() ? null : input.trim(); // Return trimmed input or null.
  }

  /**
   * Prints all available operations and displays current project information.
   */
  private void printOperations() {
    System.out.println("\nThese are the available selections. Press the Enter key to quit:");

    // Print each operation using a Lambda expression.
    operations.forEach(line -> System.out.println("  " + line));

    // Display current project status.
    if(Objects.isNull(curProject)) {
      System.out.println("\nYou are not working with a project.");
    } else {
      System.out.println("\nYou are working with project: " + curProject);
    }
  }
}
