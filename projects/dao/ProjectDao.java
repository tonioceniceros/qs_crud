/**
 * DAO class that handles all database operations (CRUD) for project-related tables.
 * Uses JDBC to connect, query, and modify data in the project database.
 */
package week11.projects.dao;

import java.math.BigDecimal; // For handling decimal values like hours
import java.sql.Connection; // Manages a connection to the database.
import java.sql.PreparedStatement; // Used to execute SQL statements safely.
import java.sql.ResultSet; // Holds data retrieved from queries.
import java.sql.SQLException; // Handles SQL errors.
import java.util.LinkedList; // Stores results in a list.
import java.util.List; // Used for lists of entities.
import java.util.Objects; // For null-checking.
import java.util.Optional; // Used to handle potentially null project results.
import week11.projects.entity.Category;
import week11.projects.entity.Material;
import week11.projects.entity.Project;
import week11.projects.entity.Step;
import week11.projects.exception.DbException;
import week11.provided.util.DaoBase; // Utility base class with common DAO helpers.

/**
 * Provides database access methods for the Project entity.
 * Handles inserts, updates, deletes, and queries involving projects.
 */
public class ProjectDao extends DaoBase {
  // Constants for table names used in SQL statements.
  private static final String CATEGORY_TABLE = "category";
  private static final String MATERIAL_TABLE = "material";
  private static final String PROJECT_TABLE = "project";
  private static final String PROJECT_CATEGORY_TABLE = "project_category";
  private static final String STEP_TABLE = "step";

  /**
   * Inserts a new project into the project table.
   * 
   * @param project The Project object containing user input.
   * @return The Project object with its auto-generated primary key.
   */
  public Project insertProject(Project project) {
    // SQL statement to insert a new project record.
    String sql = ""
        + "INSERT INTO " + PROJECT_TABLE + " "
        + "(project_name, estimated_hours, actual_hours, difficulty, notes) "
        + "VALUES (?, ?, ?, ?, ?)";

    try(Connection conn = DbConnection.getConnection()) { // Open database connection.
      startTransaction(conn); // Start a transaction.

      try(PreparedStatement stmt = conn.prepareStatement(sql)) { // Prepare the SQL statement.
        // Set each placeholder (?) with the corresponding project attribute.
        setParameter(stmt, 1, project.getProjectName(), String.class);
        setParameter(stmt, 2, project.getEstimatedHours(), BigDecimal.class);
        setParameter(stmt, 3, project.getActualHours(), BigDecimal.class);
        setParameter(stmt, 4, project.getDifficulty(), Integer.class);
        setParameter(stmt, 5, project.getNotes(), String.class);

        stmt.executeUpdate(); // Execute the insert.

        // Retrieve the auto-generated project ID and assign it to the object.
        Integer projectId = getLastInsertId(conn, PROJECT_TABLE);
        commitTransaction(conn); // Commit changes to the database.

        project.setProjectId(projectId);
        return project; // Return the updated project.
      }
      catch(Exception e) {
        rollbackTransaction(conn); // Undo changes if an error occurs.
        throw new DbException(e);
      }
    }
    catch(SQLException e) {
      throw new DbException(e); // Wrap SQL exceptions in a custom exception.
    }
  }

  /**
   * Retrieves all projects from the database without their related details.
   * 
   * @return A list of all projects ordered by name.
   */
  public List<Project> fetchAllProjects() {
    String sql = "SELECT * FROM " + PROJECT_TABLE + " ORDER BY project_name";

    try(Connection conn = DbConnection.getConnection()) {
      startTransaction(conn);

      try(PreparedStatement stmt = conn.prepareStatement(sql)) {
        try(ResultSet rs = stmt.executeQuery()) {
          List<Project> projects = new LinkedList<>();

          // Loop through each row and create a Project object.
          while(rs.next()) {
            projects.add(extract(rs, Project.class));
          }

          return projects;
        }
      }
      catch(Exception e) {
        rollbackTransaction(conn);
        throw new DbException(e);
      }
    }
    catch(SQLException e) {
      throw new DbException(e);
    }
  }

  /**
   * Retrieves one project by ID along with its materials, steps, and categories.
   * 
   * @param projectId The project ID to search for.
   * @return An Optional<Project> (empty if not found).
   */
  public Optional<Project> fetchProjectById(Integer projectId) {
    String sql = "SELECT * FROM " + PROJECT_TABLE + " WHERE project_id = ?";

    try(Connection conn = DbConnection.getConnection()) {
      startTransaction(conn);

      try {
        Project project = null;

        // Query for the main project record.
        try(PreparedStatement stmt = conn.prepareStatement(sql)) {
          setParameter(stmt, 1, projectId, Integer.class);

          try(ResultSet rs = stmt.executeQuery()) {
            if(rs.next()) {
              project = extract(rs, Project.class); // Map the result to a Project object.
            }
          }
        }

        // If project exists, load related data.
        if(Objects.nonNull(project)) {
          project.getMaterials().addAll(fetchMaterialsForProject(conn, projectId));
          project.getSteps().addAll(fetchStepsForProject(conn, projectId));
          project.getCategories().addAll(fetchCategoriesForProject(conn, projectId));
        }

        commitTransaction(conn);
        return Optional.ofNullable(project); // Return project (can be null).
      }
      catch(Exception e) {
        rollbackTransaction(conn);
        throw new DbException(e);
      }
    }
    catch(SQLException e) {
      throw new DbException(e);
    }
  }

  /**
   * Retrieves categories linked to a given project via the project_category join table.
   * 
   * @param conn Active connection from the caller.
   * @param projectId The project ID to filter categories.
   * @return List of Category objects.
   */
  private List<Category> fetchCategoriesForProject(Connection conn, Integer projectId) {
    String sql = ""
        + "SELECT c.* FROM " + CATEGORY_TABLE + " c "
        + "JOIN " + PROJECT_CATEGORY_TABLE + " pc USING (category_id) "
        + "WHERE project_id = ?";

    try(PreparedStatement stmt = conn.prepareStatement(sql)) {
      setParameter(stmt, 1, projectId, Integer.class);

      try(ResultSet rs = stmt.executeQuery()) {
        List<Category> categories = new LinkedList<>();

        while(rs.next()) {
          categories.add(extract(rs, Category.class));
        }

        return categories;
      }
    }
    catch(SQLException e) {
      throw new DbException(e);
    }
  }

  /**
   * Retrieves all steps associated with a specific project.
   * 
   * @param conn The current connection.
   * @param projectId The project ID.
   * @return List of Step objects.
   */
  private List<Step> fetchStepsForProject(Connection conn, Integer projectId) throws SQLException {
    String sql = "SELECT * FROM " + STEP_TABLE + " WHERE project_id = ?";

    try(PreparedStatement stmt = conn.prepareStatement(sql)) {
      setParameter(stmt, 1, projectId, Integer.class);

      try(ResultSet rs = stmt.executeQuery()) {
        List<Step> steps = new LinkedList<>();

        while(rs.next()) {
          steps.add(extract(rs, Step.class));
        }

        return steps;
      }
    }
  }

  /**
   * Retrieves materials linked to a specific project.
   * 
   * @param conn The current connection.
   * @param projectId The project ID.
   * @return List of Material objects.
   */
  private List<Material> fetchMaterialsForProject(Connection conn, Integer projectId)
      throws SQLException {
    String sql = "SELECT * FROM " + MATERIAL_TABLE + " WHERE project_id = ?";

    try(PreparedStatement stmt = conn.prepareStatement(sql)) {
      setParameter(stmt, 1, projectId, Integer.class);

      try(ResultSet rs = stmt.executeQuery()) {
        List<Material> materials = new LinkedList<>();

        while(rs.next()) {
          materials.add(extract(rs, Material.class));
        }

        return materials;
      }
    }
  }

  /**
   * Updates project details in the project table.
   * 
   * @param project The project with updated fields.
   * @return true if one record was updated, false otherwise.
   */
  public boolean modifyProjectDetails(Project project) {
    String sql = ""
        + "UPDATE " + PROJECT_TABLE + " SET "
        + "project_name = ?, "
        + "estimated_hours = ?, "
        + "actual_hours = ?, "
        + "difficulty = ?, "
        + "notes = ? "
        + "WHERE project_id = ?";

    try(Connection conn = DbConnection.getConnection()) {
      startTransaction(conn);

      try(PreparedStatement stmt = conn.prepareStatement(sql)) {
        // Assign updated values to each placeholder.
        setParameter(stmt, 1, project.getProjectName(), String.class);
        setParameter(stmt, 2, project.getEstimatedHours(), BigDecimal.class);
        setParameter(stmt, 3, project.getActualHours(), BigDecimal.class);
        setParameter(stmt, 4, project.getDifficulty(), Integer.class);
        setParameter(stmt, 5, project.getNotes(), String.class);
        setParameter(stmt, 6, project.getProjectId(), Integer.class);

        boolean modified = stmt.executeUpdate() == 1; // True if one record was changed.
        commitTransaction(conn);
        return modified;
      }
      catch(Exception e) {
        rollbackTransaction(conn);
        throw new DbException(e);
      }
    }
    catch(SQLException e) {
      throw new DbException(e);
    }
  }

  /**
   * Deletes a project from the database using its ID.
   * 
   * @param projectId The ID of the project to delete.
   * @return true if a project was deleted, false if not found.
   */
  public boolean deleteProject(Integer projectId) {
    String sql = "DELETE FROM " + PROJECT_TABLE + " WHERE project_id = ?";
    
    try(Connection conn = DbConnection.getConnection()) {
      startTransaction(conn);
      
      try(PreparedStatement stmt = conn.prepareStatement(sql)) {
        setParameter(stmt, 1, projectId, Integer.class);
        
        boolean deleted = stmt.executeUpdate() == 1; // True if one record was removed.
        commitTransaction(conn);
        
        return deleted;
      }
      catch(Exception e) {
        rollbackTransaction(conn);
        throw new DbException(e);
      }
    }
    catch(SQLException e) {
      throw new DbException(e);
    }
  }
}
