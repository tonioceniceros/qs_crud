-- ===============================================================
-- Project Database Schema
-- 
-- This script creates the database schema for a project management
-- application. It defines tables for projects, categories, materials,
-- steps, and the many-to-many join table (project_category).
--
-- It also inserts a sample project and related data for testing.
-- ===============================================================

-- ---------------------------------------------------------------
-- STEP 1: Drop existing tables (if they exist)
-- The order ensures dependent tables are dropped before parent tables.
-- ---------------------------------------------------------------
DROP TABLE IF EXISTS project_category;
DROP TABLE IF EXISTS material;
DROP TABLE IF EXISTS step;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS project;

-- ---------------------------------------------------------------
-- STEP 2: Create the "project" table
-- Stores the main project information.
-- ---------------------------------------------------------------
CREATE TABLE project (
  project_id INT AUTO_INCREMENT NOT NULL,       -- Unique project identifier (primary key).
  project_name VARCHAR(128) NOT NULL,           -- Name of the project.
  estimated_hours DECIMAL(7, 2),                -- Estimated time to complete.
  actual_hours DECIMAL(7, 2),                   -- Actual time spent.
  difficulty INT,                               -- Project difficulty rating (e.g., 1–5 scale).
  notes TEXT,                                   -- Optional notes or comments about the project.
  PRIMARY KEY (project_id)                      -- Defines project_id as the primary key.
);

-- ---------------------------------------------------------------
-- STEP 3: Create the "category" table
-- Holds possible project categories (e.g., Repairs, Gardening).
-- ---------------------------------------------------------------
CREATE TABLE category (
  category_id INT AUTO_INCREMENT NOT NULL,      -- Unique identifier for each category.
  category_name VARCHAR(128) NOT NULL,          -- Name of the category.
  PRIMARY KEY (category_id)                     -- Defines category_id as the primary key.
);

-- ---------------------------------------------------------------
-- STEP 4: Create the "step" table
-- Each project can have multiple ordered steps to complete.
-- ---------------------------------------------------------------
CREATE TABLE step (
  step_id INT AUTO_INCREMENT NOT NULL,          -- Unique step identifier.
  project_id INT NOT NULL,                      -- Foreign key referencing project_id.
  step_text TEXT NOT NULL,                      -- Description of the step.
  step_order INT NOT NULL,                      -- Order in which this step should be completed.
  PRIMARY KEY (step_id),                        -- Defines step_id as the primary key.
  FOREIGN KEY (project_id) REFERENCES project (project_id) ON DELETE CASCADE
  -- Cascade delete ensures that when a project is deleted,
  -- all its steps are also removed.
);

-- ---------------------------------------------------------------
-- STEP 5: Create the "material" table
-- Tracks the materials needed for each project.
-- ---------------------------------------------------------------
CREATE TABLE material (
  material_id INT AUTO_INCREMENT NOT NULL,      -- Unique material identifier.
  project_id INT NOT NULL,                      -- Foreign key referencing project_id.
  material_name VARCHAR(128) NOT NULL,          -- Name of the material.
  num_required INT,                             -- Quantity of material required.
  cost DECIMAL(7, 2),                           -- Cost per unit or total cost of material.
  PRIMARY KEY (material_id),                    -- Defines material_id as the primary key.
  FOREIGN KEY (project_id) REFERENCES project (project_id) ON DELETE CASCADE
  -- Cascade delete ensures that materials tied to a deleted project are also removed.
);

-- ---------------------------------------------------------------
-- STEP 6: Create the "project_category" join table
-- Implements a many-to-many relationship between projects and categories.
-- ---------------------------------------------------------------
CREATE TABLE project_category (
  project_id INT NOT NULL,                      -- Foreign key referencing a project.
  category_id INT NOT NULL,                     -- Foreign key referencing a category.
  FOREIGN KEY (project_id) REFERENCES project (project_id) ON DELETE CASCADE,
  FOREIGN KEY (category_id) REFERENCES category (category_id) ON DELETE CASCADE,
  UNIQUE KEY (project_id, category_id)          -- Prevents duplicate project-category pairs.
);

-- ---------------------------------------------------------------
-- STEP 7: Insert sample data
-- This adds a test project, materials, steps, and categories for demo use.
-- ---------------------------------------------------------------

-- Insert a single project record.
INSERT INTO project (project_name, estimated_hours, actual_hours, difficulty, notes)
VALUES ('Hang Door', 1, NULL, 1, 'H');

-- Insert materials needed for the project.
INSERT INTO material (project_id, material_name, num_required, cost)
VALUES (1, 'Door hangers', 2, 5.00);
INSERT INTO material (project_id, material_name, num_required, cost)
VALUES (1, 'Screws', 20, 4);

-- Insert project steps in sequential order.
INSERT INTO step (project_id, step_text, step_order)
VALUES (1, 'Align hangers on opening side', 1);
INSERT INTO step (project_id, step_text, step_order)
VALUES (1, 'Screw hangers into frame', 2);

-- Insert sample categories that can be used for multiple projects.
INSERT INTO category (category_id, category_name) VALUES (1, 'Doors and Windows');
INSERT INTO category (category_id, category_name) VALUES (2, 'Repairs');
INSERT INTO category (category_id, category_name) VALUES (3, 'Gardening');

-- Link the project to multiple categories using the join table.
INSERT INTO project_category (project_id, category_id) VALUES (1, 1);
INSERT INTO project_category (project_id, category_id) VALUES (1, 2);
