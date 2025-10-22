/**
 * Service layer class that manages project-related business logic.
 * It acts as an intermediary between the DAO and the application layer.
 */
package week11.projects.service;

import java.util.List; // For handling lists of Project objects
import java.util.NoSuchElementException; // For throwing exceptions when an ID is invalid.
import week11.projects.dao.ProjectDao; // Imports DAO class for database interactions.
import week11.projects.entity.Project; // Imports Project entity class.
import week11.projects.exception.DbException; // Imports custom exception for database errors.

/**
 * Provides methods to add, retrieve, update, and delete projects by
 * delegating operations to the ProjectDao class.
 */
public class ProjectService {
  private ProjectDao projectDao = new ProjectDao(); // Creates an instance of the DAO to handle DB operations.

  /**
   * Adds a new project by calling the DAO insert method.
   * 
   * @param project The Project object containing project details.
   * @return The same Project object with its generated primary key.
   */
  public Project addProject(Project project) {
    return projectDao.insertProject(project); // Delegate insert operation to DAO.
  }

  /**
   * Retrieves all projects from the database (basic info only).
   * 
   * @return A list of all projects.
   */
  public List<Project> fetchAllProjects() {
    return projectDao.fetchAllProjects(); // Calls DAO to get all project records.
  }

  /**
   * Retrieves detailed information for a specific project.
   * Includes materials, steps, and categories.
   * Throws an exception if the project ID is not found.
   * 
   * @param projectId The ID of the project to retrieve.
   * @return The Project object with full details.
   */
  public Project fetchProjectById(Integer projectId) {
    // Use Optional from DAO and throw an exception if no project is found.
    return projectDao.fetchProjectById(projectId).orElseThrow(() -> 
        new NoSuchElementException("Project with project ID=" + projectId + " does not exist."));
  }

  /**
   * Updates details of an existing project.
   * Throws an exception if the project does not exist in the database.
   * 
   * @param project The Project object with updated information.
   */
  public void modifyProjectDetails(Project project) {
    // If update fails (returns false), throw custom DbException.
    if(!projectDao.modifyProjectDetails(project)) {
      throw new DbException("Project with ID=" + project.getProjectId() + " does not exist.");
    }
  }

  /**
   * Deletes a project by its ID.
   * Throws an exception if the project is not found.
   * 
   * @param projectId The ID of the project to delete.
   */
  public void deleteProject(Integer projectId) {
    // If delete operation fails, throw an error message.
    if(!projectDao.deleteProject(projectId)) {
      throw new DbException("Project with ID=" + projectId + " does not exist.");
    }
  }
}
