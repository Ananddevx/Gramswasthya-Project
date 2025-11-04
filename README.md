# GramSwasthya Clinic Management System

This is an offline-first, Swing-based desktop application for managing a small rural clinic, built as a Java project.

It manages patient records, doctor schedules, and internal notifications without requiring an internet connection, using Java I/O Streams for data persistence.

## 🧑‍💻 How to Run This Project in Eclipse

To run this project, you will need:
* [Git](https://git-scm.com/downloads)
* [Eclipse IDE for Java Developers](https://www.eclipse.org/downloads/) (or any other Java IDE)

### Step-by-Step Instructions:

1.  **Clone the Repository:**
    Open a terminal (Git Bash or PowerShell) and run this command:
    ```bash
    git clone [https://github.com/Ananddevx/GramSwasthya-Clinic-System.git](https://github.com/Ananddevx/GramSwasthya-Clinic-System.git)
    ```

2.  **Import into Eclipse (Important!):**
    * Open Eclipse.
    * Go to **`File`** > **`New`** > **`Java Project`**. (Do **NOT** use "Import").
    * **Project name:** `GramSwasthya-Clinic-System`
    * **Location:** **UNCHECK** the "Use default location" box.
    * Click **`Browse...`** and select the folder you just cloned.
    * Eclipse will detect the code. Click **`Next >`**.
    * If you see a screen about `module-info.java`, **UNCHECK** the box that says "Create module-info.java".
    * Click **`Finish`**.

3.  **Run the Application:**
    * The project will appear in your "Project Explorer".
    * Navigate to `src` > `com.gramswasthya.ui` > `MainFrame.java`.
    * **Right-click `MainFrame.java`** and select **`Run As`** > **`Java Application`**.

The application will now start.