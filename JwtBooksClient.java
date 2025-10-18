import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.prefs.Preferences;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JwtBooksClient extends JFrame {
    private static final String PREF_NODE = "jwtbooksclient";
    private static final String DEFAULT_HOST = "127.0.0.1";
    private static final String DEFAULT_PORT = "5000";
    
    private Preferences prefs;
    private HttpClient httpClient;
    private String baseUrl;
    private String accessToken;
    private String refreshToken;
    
    // GUI Components
    private JTabbedPane tabbedPane;
    private JLabel statusLabel;
    private JTextArea logArea;
    private JTable booksTable;
    private DefaultTableModel booksTableModel;
    
    // Auth Tab
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton registerBtn, loginBtn, refreshBtn, logoutBtn;
    private JLabel tokenInfoLabel;
    
    // Books Tab
    private JButton getBooksBtn, getBookByIsbnBtn, getBooksByFormatBtn, getBooksByAuthorBtn;
    private JTextField isbnField, formatField, authorField;
    private JButton createBookBtn, updateBookBtn, deleteBookBtn;
    
    // Config Tab
    private JTextField hostField, portField;
    private JTextField authEndpointField, booksEndpointField, pingEndpointField;
    private JTextArea tokenArea;
    private JButton saveConfigBtn, loadConfigBtn;
    
    public JwtBooksClient() {
        prefs = Preferences.userRoot().node(PREF_NODE);
        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        
        loadConfiguration();
        initializeGUI();
        updateStatus();
    }
    
    private void loadConfiguration() {
        baseUrl = "http://" + 
                prefs.get("host", DEFAULT_HOST) + ":" + 
                prefs.get("port", DEFAULT_PORT);
        accessToken = prefs.get("accessToken", "");
        refreshToken = prefs.get("refreshToken", "");
    }
    
    private void saveConfiguration() {
        prefs.put("host", hostField.getText());
        prefs.put("port", portField.getText());
        prefs.put("authEndpoint", authEndpointField.getText());
        prefs.put("booksEndpoint", booksEndpointField.getText());
        prefs.put("pingEndpoint", pingEndpointField.getText());
        prefs.put("accessToken", accessToken);
        prefs.put("refreshToken", refreshToken);
        
        loadConfiguration();
        updateStatus();
    }
    
    private void initializeGUI() {
        setTitle("JWT Books Client - Microservicio Flask");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        // Configurar Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Usar look and feel por defecto si hay error
        }
        
        // Status bar
        statusLabel = new JLabel("Ready");
        statusLabel.setBorder(BorderFactory.createLoweredBevelBorder());
        
        // Log area
        logArea = new JTextArea(10, 50);
        logArea.setEditable(false);
        JScrollPane logScrollPane = new JScrollPane(logArea);
        
        // Tabbed pane
        tabbedPane = new JTabbedPane();
        
        // Auth Tab
        tabbedPane.addTab("Auth", createAuthPanel());
        
        // Books Tab
        tabbedPane.addTab("Books", createBooksPanel());
        
        // Config Tab
        tabbedPane.addTab("Config", createConfigPanel());
        
        // Log Tab
        tabbedPane.addTab("Log", logScrollPane);
        
        // Layout
        setLayout(new BorderLayout());
        add(tabbedPane, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }
    
    private JPanel createAuthPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel superior para Register
        JPanel registerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        registerPanel.setBorder(BorderFactory.createTitledBorder("Registro de Usuario"));
        
        registerPanel.add(new JLabel("Username:"));
        usernameField = new JTextField(15);
        usernameField.setToolTipText("Nombre de usuario");
        registerPanel.add(usernameField);
        
        registerPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField(15);
        passwordField.setToolTipText("Contraseña");
        registerPanel.add(passwordField);
        
        registerBtn = new JButton("Registrar");
        registerBtn.setBackground(new Color(76, 175, 80));
        registerBtn.setForeground(Color.BLACK);
        registerBtn.addActionListener(e -> register());
        registerPanel.add(registerBtn);
        
        // Panel medio para Login
        JPanel loginPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        loginPanel.setBorder(BorderFactory.createTitledBorder("Inicio de Sesión"));
        
        loginPanel.add(new JLabel("Username:"));
        JTextField loginUsername = new JTextField(15);
        loginUsername.setToolTipText("Nombre de usuario");
        loginPanel.add(loginUsername);
        
        loginPanel.add(new JLabel("Password:"));
        JPasswordField loginPassword = new JPasswordField(15);
        loginPassword.setToolTipText("Contraseña");
        loginPanel.add(loginPassword);
        
        loginBtn = new JButton("Iniciar Sesión");
        loginBtn.setBackground(new Color(33, 150, 243));
        loginBtn.setForeground(Color.BLACK);
        loginBtn.addActionListener(e -> login(loginUsername.getText(), new String(loginPassword.getPassword())));
        loginPanel.add(loginBtn);
        
        // Panel inferior para Token Management
        JPanel tokenPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tokenPanel.setBorder(BorderFactory.createTitledBorder("Gestión de Tokens"));
        
        refreshBtn = new JButton("Renovar Token");
        refreshBtn.setBackground(new Color(255, 152, 0));
        refreshBtn.setForeground(Color.BLACK);
        refreshBtn.addActionListener(e -> refreshTokenAction());
        tokenPanel.add(refreshBtn);
        
        logoutBtn = new JButton("Cerrar Sesión");
        logoutBtn.setBackground(new Color(244, 67, 54));
        logoutBtn.setForeground(Color.BLACK);
        logoutBtn.addActionListener(e -> logout());
        tokenPanel.add(logoutBtn);
        
        // Token info
        tokenInfoLabel = new JLabel("No hay token activo");
        tokenInfoLabel.setBorder(BorderFactory.createTitledBorder("Información del Token"));
        tokenInfoLabel.setFont(new Font("Monospaced", Font.PLAIN, 10));
        
        // Layout principal
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(registerPanel, BorderLayout.NORTH);
        topPanel.add(loginPanel, BorderLayout.CENTER);
        topPanel.add(tokenPanel, BorderLayout.SOUTH);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(tokenInfoLabel, BorderLayout.CENTER);
        
        updateTokenInfo();
        return panel;
    }
    
    private JPanel createBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel superior para operaciones GET
        JPanel getPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        getPanel.setBorder(BorderFactory.createTitledBorder("Consultar Libros"));
        
        getBooksBtn = new JButton("📚 Todos los Libros");
        getBooksBtn.setBackground(new Color(33, 150, 243));
        getBooksBtn.setForeground(Color.BLACK);
        getBooksBtn.addActionListener(e -> getBooks());
        getPanel.add(getBooksBtn);
        
        getPanel.add(new JLabel("ISBN:"));
        isbnField = new JTextField(12);
        isbnField.setToolTipText("ISBN del libro");
        getPanel.add(isbnField);
        
        getBookByIsbnBtn = new JButton("🔍 Por ISBN");
        getBookByIsbnBtn.setBackground(new Color(156, 39, 176));
        getBookByIsbnBtn.setForeground(Color.BLACK);
        getBookByIsbnBtn.addActionListener(e -> getBookByIsbn());
        getPanel.add(getBookByIsbnBtn);
        
        getPanel.add(new JLabel("Formato:"));
        formatField = new JTextField(12);
        formatField.setToolTipText("Formato del libro (Físico, Digital, etc.)");
        getPanel.add(formatField);
        
        getBooksByFormatBtn = new JButton("📖 Por Formato");
        getBooksByFormatBtn.setBackground(new Color(156, 39, 176));
        getBooksByFormatBtn.setForeground(Color.BLACK);
        getBooksByFormatBtn.addActionListener(e -> getBooksByFormat());
        getPanel.add(getBooksByFormatBtn);
        
        getPanel.add(new JLabel("Autor:"));
        authorField = new JTextField(12);
        authorField.setToolTipText("Nombre del autor");
        getPanel.add(authorField);
        
        getBooksByAuthorBtn = new JButton("✍️ Por Autor");
        getBooksByAuthorBtn.setBackground(new Color(156, 39, 176));
        getBooksByAuthorBtn.setForeground(Color.BLACK);
        getBooksByAuthorBtn.addActionListener(e -> getBooksByAuthor());
        getPanel.add(getBooksByAuthorBtn);
        
        // Panel medio para operaciones CRUD
        JPanel crudPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        crudPanel.setBorder(BorderFactory.createTitledBorder("Gestión de Libros"));
        
        createBookBtn = new JButton("➕ Crear Libro");
        createBookBtn.setBackground(new Color(76, 175, 80));
        createBookBtn.setForeground(Color.BLACK);
        createBookBtn.addActionListener(e -> createBook());
        crudPanel.add(createBookBtn);
        
        updateBookBtn = new JButton("✏️ Actualizar Libro");
        updateBookBtn.setBackground(new Color(255, 152, 0));
        updateBookBtn.setForeground(Color.BLACK);
        updateBookBtn.addActionListener(e -> updateBook());
        crudPanel.add(updateBookBtn);
        
        deleteBookBtn = new JButton("🗑️ Eliminar Libro");
        deleteBookBtn.setBackground(new Color(244, 67, 54));
        deleteBookBtn.setForeground(Color.BLACK);
        deleteBookBtn.addActionListener(e -> deleteBook());
        crudPanel.add(deleteBookBtn);
        
        // Tabla de libros
        String[] columnNames = {"ISBN", "Título", "Autor", "Año", "Género", "Precio", "Stock", "Formato"};
        booksTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        booksTable = new JTable(booksTableModel);
        booksTable.setRowHeight(25);
        booksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        booksTable.getTableHeader().setReorderingAllowed(false);
        
        JScrollPane tableScrollPane = new JScrollPane(booksTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Lista de Libros"));
        tableScrollPane.setPreferredSize(new Dimension(0, 300));
        
        // Layout principal
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(getPanel, BorderLayout.NORTH);
        topPanel.add(crudPanel, BorderLayout.SOUTH);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(tableScrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createConfigPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel superior para configuración del servidor
        JPanel serverPanel = new JPanel(new GridBagLayout());
        serverPanel.setBorder(BorderFactory.createTitledBorder("Configuración del Servidor"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Host and Port
        gbc.gridx = 0; gbc.gridy = 0;
        serverPanel.add(new JLabel("Host:"), gbc);
        gbc.gridx = 1;
        hostField = new JTextField(prefs.get("host", DEFAULT_HOST), 20);
        hostField.setToolTipText("Dirección IP del servidor");
        serverPanel.add(hostField, gbc);
        
        gbc.gridx = 2;
        serverPanel.add(new JLabel("Puerto:"), gbc);
        gbc.gridx = 3;
        portField = new JTextField(prefs.get("port", DEFAULT_PORT), 10);
        portField.setToolTipText("Puerto del servidor");
        serverPanel.add(portField, gbc);
        
        // Endpoints
        gbc.gridx = 0; gbc.gridy = 1;
        serverPanel.add(new JLabel("Auth Endpoint:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        authEndpointField = new JTextField(prefs.get("authEndpoint", "/auth"), 30);
        authEndpointField.setToolTipText("Endpoint para autenticación");
        serverPanel.add(authEndpointField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        serverPanel.add(new JLabel("Books Endpoint:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        booksEndpointField = new JTextField(prefs.get("booksEndpoint", "/api/books"), 30);
        booksEndpointField.setToolTipText("Endpoint para libros");
        serverPanel.add(booksEndpointField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1;
        serverPanel.add(new JLabel("Health Endpoint:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        pingEndpointField = new JTextField(prefs.get("pingEndpoint", "/health"), 30);
        pingEndpointField.setToolTipText("Endpoint para verificar salud del servidor");
        serverPanel.add(pingEndpointField, gbc);
        
        // Panel medio para token manual
        JPanel tokenPanel = new JPanel(new BorderLayout());
        tokenPanel.setBorder(BorderFactory.createTitledBorder("Token Manual (Para Testing)"));
        
        tokenArea = new JTextArea(8, 50);
        tokenArea.setToolTipText("Pega aquí un token JWT JSON para pruebas manuales");
        tokenArea.setFont(new Font("Monospaced", Font.PLAIN, 10));
        JScrollPane tokenScrollPane = new JScrollPane(tokenArea);
        tokenPanel.add(tokenScrollPane, BorderLayout.CENTER);
        
        // Panel inferior para botones
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        saveConfigBtn = new JButton("💾 Guardar Configuración");
        saveConfigBtn.setBackground(new Color(76, 175, 80));
        saveConfigBtn.setForeground(Color.BLACK);
        saveConfigBtn.addActionListener(e -> saveConfiguration());
        buttonPanel.add(saveConfigBtn);
        
        loadConfigBtn = new JButton("🔄 Cargar Configuración");
        loadConfigBtn.setBackground(new Color(33, 150, 243));
        loadConfigBtn.setForeground(Color.BLACK);
        loadConfigBtn.addActionListener(e -> loadConfigFromFields());
        buttonPanel.add(loadConfigBtn);
        
        // Layout principal
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(serverPanel, BorderLayout.NORTH);
        topPanel.add(tokenPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        panel.add(topPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void loadConfigFromFields() {
        loadConfiguration();
        updateTokenInfo();
        updateStatus();
    }
    
    private void updateStatus() {
        SwingUtilities.invokeLater(() -> {
            if (isBackendHealthy()) {
                statusLabel.setText("🟢 Backend: Conectado y funcionando correctamente");
                statusLabel.setForeground(new Color(76, 175, 80));
            } else {
                statusLabel.setText("🔴 Backend: Error de conexión - Verifica que el servidor esté corriendo");
                statusLabel.setForeground(new Color(244, 67, 54));
            }
        });
    }
    
    private boolean isBackendHealthy() {
        try {
            String pingUrl = baseUrl + prefs.get("pingEndpoint", "/health");
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(pingUrl))
                    .timeout(Duration.ofSeconds(5))
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, 
                    HttpResponse.BodyHandlers.ofString());
            
            logRequest("GET", pingUrl, null, response);
            return response.statusCode() == 200;
        } catch (Exception e) {
            log("Ping failed: " + e.getMessage());
            return false;
        }
    }
    
    private void register() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor completa todos los campos");
            return;
        }
        
        String json = String.format(
            "{\"username\":\"%s\",\"password\":\"%s\"}", 
            username, password);
        
        makeRequest("POST", baseUrl + prefs.get("authEndpoint", "/auth") + "/register", 
                   json, "application/json", false);
    }
    
    private void login(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password");
            return;
        }
        
        String json = String.format(
            "{\"username\":\"%s\",\"password\":\"%s\"}", 
            username, password);
        
        makeRequest("POST", baseUrl + prefs.get("authEndpoint", "/auth") + "/login", 
                   json, "application/json", false);
    }
    
    private void refreshTokenAction() {
        if (refreshToken.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay refresh token disponible");
            return;
        }
        
        // Refresh token se envía en el header Authorization
        makeRequest("POST", baseUrl + prefs.get("authEndpoint", "/auth") + "/refresh", 
                   null, null, false);
    }
    
    private void logout() {
        if (accessToken.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay access token disponible");
            return;
        }
        
        // Logout solo necesita Authorization header con access token
        makeRequest("POST", baseUrl + prefs.get("authEndpoint", "/auth") + "/logout", 
                   null, null, true);
    }
    
    private void getBooks() {
        makeRequest("GET", baseUrl + prefs.get("booksEndpoint", "/api/books"), 
                   null, null, true);
    }
    
    private void getBookByIsbn() {
        String isbn = isbnField.getText();
        if (isbn.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter ISBN");
            return;
        }
        
        String url = baseUrl + prefs.get("booksEndpoint", "/api/books") + "/ISBN?isbn=" + isbn;
        makeRequest("GET", url, null, null, true);
    }
    
    private void getBooksByFormat() {
        String format = formatField.getText();
        if (format.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter format");
            return;
        }
        
        String url = baseUrl + prefs.get("booksEndpoint", "/api/books") + "/format/?format=" + format;
        makeRequest("GET", url, null, null, true);
    }
    
    private void getBooksByAuthor() {
        String author = authorField.getText();
        if (author.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter author name");
            return;
        }
        
        String url = baseUrl + prefs.get("booksEndpoint", "/api/books") + "/autor/?name=" + author;
        makeRequest("GET", url, null, null, true);
    }
    
    private void createBook() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        JTextField isbnField = new JTextField(20);
        JTextField tituloField = new JTextField(20);
        JTextField autorField = new JTextField(20);
        JTextField formatoField = new JTextField(20);
        JTextField precioField = new JTextField(20);
        JTextField descripcionField = new JTextField(20);
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("ISBN:"), gbc);
        gbc.gridx = 1;
        panel.add(isbnField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Título:"), gbc);
        gbc.gridx = 1;
        panel.add(tituloField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Autor:"), gbc);
        gbc.gridx = 1;
        panel.add(autorField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Formato:"), gbc);
        gbc.gridx = 1;
        panel.add(formatoField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Precio:"), gbc);
        gbc.gridx = 1;
        panel.add(precioField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Descripción (opcional):"), gbc);
        gbc.gridx = 1;
        panel.add(descripcionField, gbc);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Crear Nuevo Libro", 
                                                 JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                double price = Double.parseDouble(precioField.getText());
                
                String json = String.format(
                    "{\"isbn\":\"%s\",\"titulo\":\"%s\",\"autor\":\"%s\",\"formato\":\"%s\",\"precio\":%.2f,\"descripcion\":\"%s\"}",
                    isbnField.getText(), tituloField.getText(), autorField.getText(), 
                    formatoField.getText(), price, descripcionField.getText());
                
                makeRequest("POST", baseUrl + prefs.get("booksEndpoint", "/api/books") + "/create", 
                           json, "application/json", true);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Formato de precio inválido: " + e.getMessage());
            }
        }
    }
    
    private void updateBook() {
        String isbn = JOptionPane.showInputDialog(this, "ISBN del libro a actualizar:");
        if (isbn == null || isbn.isEmpty()) return;
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        JTextField tituloField = new JTextField(20);
        JTextField autorField = new JTextField(20);
        JTextField formatoField = new JTextField(20);
        JTextField precioField = new JTextField(20);
        JTextField descripcionField = new JTextField(20);
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("ISBN (no editable):"), gbc);
        gbc.gridx = 1;
        JTextField isbnDisplay = new JTextField(isbn);
        isbnDisplay.setEditable(false);
        isbnDisplay.setBackground(Color.LIGHT_GRAY);
        panel.add(isbnDisplay, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Título (opcional):"), gbc);
        gbc.gridx = 1;
        panel.add(tituloField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Autor (opcional):"), gbc);
        gbc.gridx = 1;
        panel.add(autorField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Formato (opcional):"), gbc);
        gbc.gridx = 1;
        panel.add(formatoField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Precio (opcional):"), gbc);
        gbc.gridx = 1;
        panel.add(precioField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Descripción (opcional):"), gbc);
        gbc.gridx = 1;
        panel.add(descripcionField, gbc);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Actualizar Libro - ISBN: " + isbn, 
                                                 JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                StringBuilder jsonBuilder = new StringBuilder();
                jsonBuilder.append("{\"isbn\":\"").append(isbn).append("\"");
                
                if (!tituloField.getText().isEmpty()) {
                    jsonBuilder.append(",\"titulo\":\"").append(tituloField.getText()).append("\"");
                }
                if (!autorField.getText().isEmpty()) {
                    jsonBuilder.append(",\"autor\":\"").append(autorField.getText()).append("\"");
                }
                if (!formatoField.getText().isEmpty()) {
                    jsonBuilder.append(",\"formato\":\"").append(formatoField.getText()).append("\"");
                }
                if (!precioField.getText().isEmpty()) {
                    double price = Double.parseDouble(precioField.getText());
                    jsonBuilder.append(",\"precio\":").append(price);
                }
                if (!descripcionField.getText().isEmpty()) {
                    jsonBuilder.append(",\"descripcion\":\"").append(descripcionField.getText()).append("\"");
                }
                
                jsonBuilder.append("}");
                
                makeRequest("PUT", baseUrl + prefs.get("booksEndpoint", "/api/books") + "/update", 
                           jsonBuilder.toString(), "application/json", true);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Formato de precio inválido: " + e.getMessage());
            }
        }
    }
    
    private void deleteBook() {
        String isbn = JOptionPane.showInputDialog(this, "ISBN del libro a eliminar:");
        if (isbn == null || isbn.isEmpty()) return;
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "¿Estás seguro de que quieres eliminar el libro con ISBN: " + isbn + "?\n\nEsta acción no se puede deshacer.", 
            "Confirmar Eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            makeRequest("DELETE", baseUrl + prefs.get("booksEndpoint", "/api/books") + "/delete?isbn=" + isbn, 
                       null, null, true);
        }
    }
    
    private void makeRequest(String method, String url, String body, String contentType, boolean requireAuth) {
        new Thread(() -> {
            try {
                HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofSeconds(30));
                
                if (requireAuth && !accessToken.isEmpty()) {
                    requestBuilder.header("Authorization", "Bearer " + accessToken);
                } else if (url.contains("/refresh") && !refreshToken.isEmpty()) {
                    requestBuilder.header("Authorization", "Bearer " + refreshToken);
                }
                
                if (body != null && !body.isEmpty()) {
                    requestBuilder.header("Content-Type", contentType);
                    requestBuilder.method(method, HttpRequest.BodyPublishers.ofString(body));
                } else {
                    requestBuilder.method(method, HttpRequest.BodyPublishers.noBody());
                }
                
                HttpRequest request = requestBuilder.build();
                HttpResponse<String> response = httpClient.send(request, 
                        HttpResponse.BodyHandlers.ofString());
                
                logRequest(method, url, body, response);
                
                if (response.statusCode() == 401 && requireAuth) {
                    // Try to refresh token and retry
                    if (refreshToken()) {
                        // Retry with new token
                        requestBuilder.header("Authorization", "Bearer " + accessToken);
                        request = requestBuilder.build();
                        response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                        logRequest(method + " (retry)", url, body, response);
                    }
                }
                
                handleResponse(response, url);
                
            } catch (Exception e) {
                log("Request failed: " + e.getMessage());
                SwingUtilities.invokeLater(() -> 
                    JOptionPane.showMessageDialog(this, "Request failed: " + e.getMessage()));
            }
        }).start();
    }
    
    private boolean refreshToken() {
        if (refreshToken.isEmpty()) {
            return false;
        }
        
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + prefs.get("authEndpoint", "/auth") + "/refresh"))
                    .header("Authorization", "Bearer " + refreshToken)
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, 
                    HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                parseTokenResponse(response.body());
                return true;
            }
        } catch (Exception e) {
            log("Token refresh failed: " + e.getMessage());
        }
        return false;
    }
    
    private void handleResponse(HttpResponse<String> response, String url) {
        SwingUtilities.invokeLater(() -> {
            if (url.contains("/auth/")) {
                if (response.statusCode() == 200) {
                    parseTokenResponse(response.body());
                } else {
                    JOptionPane.showMessageDialog(this, "Auth failed: " + response.body());
                }
            } else if (url.contains("/api/books")) {
                if (response.statusCode() == 200) {
                    parseBooksXml(response.body());
                } else {
                    JOptionPane.showMessageDialog(this, "Books request failed: " + response.body());
                }
            }
            
            updateStatus();
        });
    }
    
    private void parseTokenResponse(String responseBody) {
        try {
            // Simple JSON parsing for token response
            String accessTokenPattern = "\"access_token\"\\s*:\\s*\"([^\"]+)\"";
            String refreshTokenPattern = "\"refresh_token\"\\s*:\\s*\"([^\"]+)\"";
            
            Pattern accessPattern = Pattern.compile(accessTokenPattern);
            Pattern refreshPattern = Pattern.compile(refreshTokenPattern);
            
            Matcher accessMatcher = accessPattern.matcher(responseBody);
            Matcher refreshMatcher = refreshPattern.matcher(responseBody);
            
            if (accessMatcher.find()) {
                accessToken = accessMatcher.group(1);
                prefs.put("accessToken", accessToken);
            }
            
            if (refreshMatcher.find()) {
                refreshToken = refreshMatcher.group(1);
                prefs.put("refreshToken", refreshToken);
            }
            
            updateTokenInfo();
            log("Tokens updated successfully");
            
        } catch (Exception e) {
            log("Failed to parse token response: " + e.getMessage());
        }
    }
    
    private void parseBooksXml(String xmlContent) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new ByteArrayInputStream(xmlContent.getBytes(StandardCharsets.UTF_8)));
            
            // Clear existing table data
            booksTableModel.setRowCount(0);
            
            NodeList bookNodes = document.getElementsByTagName("libro");
            for (int i = 0; i < bookNodes.getLength(); i++) {
                Element book = (Element) bookNodes.item(i);
                
                String isbn = getElementText(book, "isbn");
                String title = getElementText(book, "titulo");
                String author = getElementText(book, "autor");
                String year = getElementText(book, "año");
                String genre = getElementText(book, "genero");
                String price = getElementText(book, "precio");
                String stock = getElementText(book, "stock");
                String format = getElementText(book, "formato");
                
                booksTableModel.addRow(new Object[]{isbn, title, author, year, genre, price, stock, format});
            }
            
            log("Parsed " + bookNodes.getLength() + " books from XML");
            
        } catch (Exception e) {
            log("Failed to parse XML: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Failed to parse XML response: " + e.getMessage());
        }
    }
    
    private String getElementText(Element parent, String tagName) {
        NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() > 0) {
            return nodes.item(0).getTextContent();
        }
        return "";
    }
    
    private void updateTokenInfo() {
        SwingUtilities.invokeLater(() -> {
            if (accessToken.isEmpty()) {
                tokenInfoLabel.setText("<html><b>Estado:</b> No hay token activo<br/><b>Acción:</b> Inicia sesión para obtener un token</html>");
                return;
            }
            
            try {
                // Decode JWT payload
                String[] parts = accessToken.split("\\.");
                if (parts.length >= 2) {
                    String payload = new String(Base64.getUrlDecoder().decode(parts[1]));
                    // Parse JSON payload for better display
                    String username = "N/A";
                    String exp = "N/A";
                    String type = "N/A";
                    
                    if (payload.contains("\"sub\"")) {
                        int start = payload.indexOf("\"sub\":\"") + 7;
                        int end = payload.indexOf("\"", start);
                        if (start > 6 && end > start) {
                            username = payload.substring(start, end);
                        }
                    }
                    
                    if (payload.contains("\"exp\"")) {
                        int start = payload.indexOf("\"exp\":") + 6;
                        int end = payload.indexOf(",", start);
                        if (end == -1) end = payload.indexOf("}", start);
                        if (start > 5 && end > start) {
                            long expTime = Long.parseLong(payload.substring(start, end));
                            exp = new java.util.Date(expTime * 1000).toString();
                        }
                    }
                    
                    if (payload.contains("\"type\"")) {
                        int start = payload.indexOf("\"type\":\"") + 8;
                        int end = payload.indexOf("\"", start);
                        if (start > 7 && end > start) {
                            type = payload.substring(start, end);
                        }
                    }
                    
                    tokenInfoLabel.setText("<html><b>Estado:</b> Token activo ✅<br/>" +
                                         "<b>Usuario:</b> " + username + "<br/>" +
                                         "<b>Tipo:</b> " + type + "<br/>" +
                                         "<b>Expira:</b> " + exp + "<br/>" +
                                         "<b>Token:</b> " + accessToken.substring(0, 30) + "...</html>");
                } else {
                    tokenInfoLabel.setText("<html><b>Estado:</b> Token activo ✅<br/><b>Token:</b> " + accessToken.substring(0, 30) + "...</html>");
                }
            } catch (Exception e) {
                tokenInfoLabel.setText("<html><b>Estado:</b> Token activo ✅<br/><b>Token:</b> " + accessToken.substring(0, 30) + "...</html>");
            }
        });
    }
    
    private void logRequest(String method, String url, String body, HttpResponse<String> response) {
        StringBuilder logEntry = new StringBuilder();
        logEntry.append("=== ").append(method).append(" ").append(url).append(" ===\n");
        logEntry.append("Status: ").append(response.statusCode()).append("\n");
        logEntry.append("Response: ").append(response.body()).append("\n");
        if (body != null) {
            logEntry.append("Request Body: ").append(body).append("\n");
        }
        logEntry.append("\n");
        
        log(logEntry.toString());
    }
    
    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            new JwtBooksClient().setVisible(true);
        });
    }
}