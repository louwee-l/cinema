package ru.coursework.cinema.client;
import com.caucho.hessian.client.HessianProxyFactory; import com.formdev.flatlaf.FlatLightLaf; import javax.swing.table.DefaultTableModel; import java.time.LocalDateTime; import java.math.BigDecimal; import java.time.LocalDate; import ru.coursework.cinema.common.ClientDto; import java.awt.*; import javax.swing.*;
import ru.coursework.cinema.common.*; import javax.swing.*; import javax.swing.border.EmptyBorder; import java.awt.*; import java.util.List;
public class CinemaClient {
 private final CinemaService service;
 private final JPanel content = new JPanel(new BorderLayout(16, 16));
 private final JPanel cards = new JPanel(new GridLayout(0, 3, 16, 16));
 private final JTextField search = new JTextField(18);

 private CinemaClient(CinemaService s) {
  service = s;
 }

 public static void main(String[] args) throws Exception {
  FlatLightLaf.setup();
  UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));
  CinemaService service = (CinemaService) new HessianProxyFactory().create(CinemaService.class, "http://localhost:8080/cinema");
  SwingUtilities.invokeLater(() -> new CinemaClient(service).show());
 }

 private void show() {
  JFrame frame = new JFrame("Cinema — управление кинотеатром");
  frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
  frame.setSize(1180, 760);
  frame.setLocationRelativeTo(null);
  JPanel root = new JPanel(new BorderLayout());
  root.setBackground(new Color(246, 248, 252));
  JPanel side = new JPanel();
  side.setBackground(new Color(25, 43, 72));
  side.setPreferredSize(new Dimension(220, 0));
  side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
  side.setBorder(new EmptyBorder(24, 16, 20, 16));
  JLabel logo = new JLabel("  CINEMA");
  logo.setForeground(Color.WHITE);
  logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
  side.add(logo);
  side.add(Box.createVerticalStrut(35));
  for (String item : new String[]{"Главная", "Фильмы", "Залы", "Сеансы", "Клиенты", "Билеты"}) {
   JButton b = new JButton(item);
   b.setMaximumSize(new Dimension(190, 42));
   b.setAlignmentX(Component.LEFT_ALIGNMENT);
   b.setForeground(Color.WHITE);
   b.setBackground(new Color(25, 43, 72));
   b.setBorderPainted(false);
   b.setFocusPainted(false);
   b.setHorizontalAlignment(SwingConstants.LEFT);
   b.addActionListener(e -> {
    if (item.equals("Фильмы")) {
     loadMovies();
    } else if (item.equals("Главная")) {
     showDashboard();
    } else if (item.equals("Залы")) {
     loadHalls();
    } else if (item.equals("Сеансы")) {
     loadSessions();
    } else if (item.equals("Клиенты")) {
     loadClients();
    } else if (item.equals("Билеты")) {
     loadTickets();
    } else {
     JOptionPane.showMessageDialog(
             frame,
             "Этот раздел пока находится в разработке."
     );
    }
   });
   side.add(b);
   side.add(Box.createVerticalStrut(7));
  }
  root.add(side, BorderLayout.WEST);
  content.setBorder(new EmptyBorder(24, 28, 24, 28));
  content.setBackground(new Color(246, 248, 252));
  root.add(content, BorderLayout.CENTER);
  frame.setContentPane(root);
  showDashboard();
  frame.setVisible(true);
 }

 private void showDashboard() {
  content.removeAll();
  content.setLayout(new BorderLayout(0, 20));

  // Верхняя часть с изображением кинотеатра
  Image image = new ImageIcon(
          getClass().getResource("/images/cinema_bg.jpg")
  ).getImage();

  JPanel hero = new JPanel() {
   @Override
   protected void paintComponent(Graphics g) {
    super.paintComponent(g);

    Graphics2D g2 = (Graphics2D) g.create();

    g2.setRenderingHint(
            RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON
    );

    g2.drawImage(image, 0, 0, getWidth(), getHeight(), this);

    // Затемнение нижней части изображения
    g2.setColor(new Color(0, 0, 0, 90));
    g2.fillRect(0, 0, getWidth(), getHeight());

    // Приветствие
    String welcome = "Добро пожаловать!";
    g2.setFont(new Font("Segoe UI", Font.BOLD, 40));

    FontMetrics fm = g2.getFontMetrics();
    int x = (getWidth() - fm.stringWidth(welcome)) / 2;
    int y = getHeight() / 2 + 100;

    // Свечение
    g2.setColor(new Color(30, 180, 255, 160));
    for (int dx = -3; dx <= 3; dx++) {
     for (int dy = -3; dy <= 3; dy++) {
      g2.drawString(welcome, x + dx, y + dy);
     }
    }

    // Тень и основной текст
    g2.setColor(Color.BLACK);
    g2.drawString(welcome, x + 2, y + 3);

    g2.setColor(Color.WHITE);
    g2.drawString(welcome, x, y);

    String subtitle = "Ваш мир кино начинается здесь";
    g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
    fm = g2.getFontMetrics();

    x = (getWidth() - fm.stringWidth(subtitle)) / 2;
    y += 42;

    g2.setColor(Color.WHITE);
    g2.drawString(subtitle, x, y);

    g2.dispose();
   }
  };

  hero.setPreferredSize(new Dimension(900, 390));
  content.add(hero, BorderLayout.NORTH);

  // Нижняя часть со статистикой
  JPanel bottom = new JPanel(new BorderLayout(0, 15));
  bottom.setOpaque(false);

  JLabel heading = new JLabel("Кинотеатр сегодня");
  heading.setFont(new Font("Segoe UI", Font.BOLD, 24));

  bottom.add(heading, BorderLayout.NORTH);

  JPanel stats = new JPanel(new GridLayout(1, 3, 18, 18));
  stats.setOpaque(false);

  stats.add(stat(
          "Фильмов в прокате",
          safe(service::countMoviesInRelease)
  ));

  stats.add(stat(
          "Сеансов сегодня",
          safe(service::countSessionsToday)
  ));

  stats.add(stat(
          "Оплаченных билетов",
          safe(service::countPaidTickets)
  ));

  bottom.add(stats, BorderLayout.CENTER);
  content.add(bottom, BorderLayout.CENTER);

  content.revalidate();
  content.repaint();
 }

 private JLabel glowLabel(String text) {
  return new JLabel(text) {
   @Override
   protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(
            RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON
    );

    FontMetrics fm = g2.getFontMetrics(getFont());
    int x = (getWidth() - fm.stringWidth(getText())) / 2;
    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

    g2.setFont(getFont());
    g2.setColor(new Color(40, 190, 255, 100));

    for (int dx = -4; dx <= 4; dx++) {
     for (int dy = -4; dy <= 4; dy++) {
      g2.drawString(getText(), x + dx, y + dy);
     }
    }

    g2.setColor(new Color(0, 0, 0, 180));
    g2.drawString(getText(), x + 2, y + 3);

    g2.setColor(Color.WHITE);
    g2.drawString(getText(), x, y);

    g2.dispose();
   }
  };
 }

 private long safe(CountCall c) {
  try {
   return c.get();
  } catch (Exception e) {
   return 0;
  }
 }

 private interface CountCall {
  long get() throws Exception;
 }

 private JPanel stat(String title, long value) {
  JPanel p = cardPanel();
  p.setLayout(new BorderLayout(8, 8));
  JLabel t = new JLabel(title);
  t.setForeground(new Color(95, 108, 128));
  JLabel v = new JLabel(String.valueOf(value));
  v.setFont(new Font("Segoe UI", Font.BOLD, 32));
  v.setForeground(new Color(35, 91, 170));
  p.add(t, BorderLayout.NORTH);
  p.add(v, BorderLayout.CENTER);
  return p;
 }

 private void loadMovies() {
  content.removeAll();
  JPanel top = new JPanel(new BorderLayout(12, 12));
  top.setOpaque(false);
  JLabel h = new JLabel("Фильмы");
  h.setFont(new Font("Segoe UI", Font.BOLD, 27));
  top.add(h, BorderLayout.WEST);
  JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT));
  tools.setOpaque(false);
  search.setPreferredSize(new Dimension(220, 36));
  JButton find = new JButton("Найти"), add = new JButton("Добавить"), refresh = new JButton("Обновить");
  tools.add(search);
  tools.add(find);
  tools.add(add);
  tools.add(refresh);
  top.add(tools, BorderLayout.SOUTH);
  content.add(top, BorderLayout.NORTH);
  cards.removeAll();
  cards.setOpaque(false);
  JScrollPane scroll = new JScrollPane(cards);
  scroll.setBorder(null);
  scroll.getViewport().setOpaque(false);
  content.add(scroll, BorderLayout.CENTER);
  find.addActionListener(e -> refreshCards());
  refresh.addActionListener(e -> refreshCards());
  add.addActionListener(e -> editMovie(null));
  refreshCards();
  content.revalidate();
  content.repaint();
 }

 private void refreshCards() {
  cards.removeAll();
  try {
   List<MovieDto> list = service.findMovies(search.getText());
   for (MovieDto m : list) cards.add(movieCard(m));
  } catch (Exception e) {
   error(e);
  }
  cards.revalidate();
  cards.repaint();
 }

 private JPanel movieCard(MovieDto m) {
  JPanel p = cardPanel();
  p.setLayout(new BorderLayout(8, 8));
  JLabel poster = new JLabel("ПОСТЕР", SwingConstants.CENTER);
  poster.setPreferredSize(new Dimension(220, 320));
  poster.setMinimumSize(new Dimension(220, 320));
  poster.setOpaque(true);
  poster.setBackground(new Color(229, 236, 247));

  if (m.getPosterPath() != null && !m.getPosterPath().isBlank()) {
   try {
    ImageIcon original = new ImageIcon(m.getPosterPath());

    int originalWidth = original.getIconWidth();
    int originalHeight = original.getIconHeight();

    if (originalWidth > 0 && originalHeight > 0) {
     double scale = Math.min(
             220.0 / originalWidth,
             320.0 / originalHeight
     );

     int width = (int) (originalWidth * scale);
     int height = (int) (originalHeight * scale);

     Image img = original.getImage().getScaledInstance(
             width, height, Image.SCALE_SMOOTH
     );

     poster.setText("");
     poster.setIcon(new ImageIcon(img));
    }
   } catch (Exception ignored) {
   }
  }

  p.add(poster, BorderLayout.NORTH);
  JPanel info = new JPanel();
  info.setOpaque(false);
  info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
  JLabel title = new JLabel(m.getTitle());
  title.setFont(new Font("Segoe UI", Font.BOLD, 17));
  JLabel detail = new JLabel(m.getGenre() + " • " + m.getDurationMinutes() + " мин. • " + m.getAgeRating());
  JLabel status = new JLabel(m.getStatus());
  status.setForeground("В прокате".equals(m.getStatus()) ? new Color(30, 145, 85) : Color.GRAY);
  info.add(title);
  info.add(Box.createVerticalStrut(5));
  info.add(detail);
  info.add(status);
  p.add(info, BorderLayout.CENTER);
  JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
  actions.setOpaque(false);
  JButton edit = new JButton("Изменить"), del = new JButton("Удалить");
  edit.addActionListener(e -> editMovie(m));
  del.addActionListener(e -> {
   if (JOptionPane.showConfirmDialog(p, "Удалить фильм?", "Подтверждение", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
    try {
     service.deleteMovie(m.getId());
     refreshCards();
    } catch (Exception ex) {
     error(ex);
    }
  });
  actions.add(edit);
  actions.add(del);
  p.add(actions, BorderLayout.SOUTH);
  return p;
 }

 private JPanel cardPanel() {
  JPanel p = new JPanel();
  p.setBackground(Color.WHITE);
  p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)), new EmptyBorder(12, 12, 12, 12)));
  return p;
 }

 private void editMovie(MovieDto old) {
  JTextField title = new JTextField(old == null ? "" : old.getTitle()), genre = new JTextField(old == null ? "" : old.getGenre()), duration = new JTextField(old == null ? "" : String.valueOf(old.getDurationMinutes())), age = new JTextField(old == null ? "16+" : old.getAgeRating()), poster = new JTextField(old == null ? "" : old.getPosterPath());
  JComboBox<String> status = new JComboBox<>(new String[]{"В прокате", "Снят с проката"});
  if (old != null) status.setSelectedItem(old.getStatus());
  Object[] fields = {"Название", title, "Жанр", genre, "Длительность (мин)", duration, "Возрастной рейтинг", age, "Путь к постеру", poster, "Статус", status};
  if (JOptionPane.showConfirmDialog(content, fields, old == null ? "Добавить фильм" : "Изменить фильм", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION)
   return;
  try {
   MovieDto d = new MovieDto(old == null ? null : old.getId(), title.getText(), genre.getText(), Integer.parseInt(duration.getText()), age.getText(), "", poster.getText(), (String) status.getSelectedItem());
   service.saveMovie(d);
   refreshCards();
  } catch (Exception e) {
   error(e);
  }
 }

 private void error(Exception e) {
  String msg = e.getMessage() == null ? "Не удалось выполнить операцию" : e.getMessage();
  JOptionPane.showMessageDialog(content, msg, "Ошибка", JOptionPane.ERROR_MESSAGE);
 }

 private void loadHalls() {
  content.removeAll();

  JLabel title = new JLabel("Кинозалы");
  title.setFont(new Font("Segoe UI", Font.BOLD, 27));
  content.add(title, BorderLayout.NORTH);

  String[] columns = {"ID", "Название зала", "Количество мест", "Тип"};

  DefaultTableModel model = new DefaultTableModel(columns, 0) {
   @Override
   public boolean isCellEditable(int row, int column) {
    return false;
   }
  };

  JTable table = new JTable(model);
  table.setRowHeight(32);

  JButton add = new JButton("Добавить");
  JButton edit = new JButton("Изменить");
  JButton delete = new JButton("Удалить");
  JButton refresh = new JButton("Обновить");

  JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
  buttons.setOpaque(true);
  buttons.setBackground(new java.awt.Color(245, 245, 245));
  buttons.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
  buttons.add(add);
  buttons.add(edit);
  buttons.add(delete);
  buttons.add(refresh);

  JPanel center = new JPanel(new BorderLayout(10, 10));
  center.add(new JScrollPane(table), BorderLayout.CENTER);
  center.add(buttons, BorderLayout.NORTH);

  content.add(buttons, BorderLayout.NORTH);

  JPanel tablePanel = new JPanel(new BorderLayout());
  tablePanel.setOpaque(false);
  tablePanel.setBorder(
          javax.swing.BorderFactory.createEmptyBorder(12, 0, 0, 0)
  );
  tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);

  content.add(tablePanel, BorderLayout.CENTER);

  Runnable updateTable = () -> {
   model.setRowCount(0);
   try {
    for (HallDto hall : service.findHalls()) {
     model.addRow(new Object[]{
             hall.getId(),
             hall.getName(),
             hall.getSeatCount(),
             hall.getType()
     });
    }
   } catch (Exception e) {
    error(e);
   }
  };

  add.addActionListener(e -> editHall(null, updateTable));

  edit.addActionListener(e -> {
   int row = table.getSelectedRow();

   if (row == -1) {
    JOptionPane.showMessageDialog(content, "Выберите зал.");
    return;
   }

   long id = ((Number) model.getValueAt(row, 0)).longValue();

   try {
    HallDto hall = service.findHalls().stream()
            .filter(h -> h.getId().equals(id))
            .findFirst().orElse(null);

    if (hall != null) {
     editHall(hall, updateTable);
    }
   } catch (Exception ex) {
    error(ex);
   }
  });

  delete.addActionListener(e -> {
   int row = table.getSelectedRow();

   if (row == -1) {
    JOptionPane.showMessageDialog(content, "Выберите зал.");
    return;
   }

   long id = ((Number) model.getValueAt(row, 0)).longValue();

   if (JOptionPane.showConfirmDialog(
           content, "Удалить выбранный зал?",
           "Подтверждение", JOptionPane.YES_NO_OPTION
   ) == JOptionPane.YES_OPTION) {
    try {
     service.deleteHall(id);
     updateTable.run();
    } catch (Exception ex) {
     error(ex);
    }
   }
  });

  refresh.addActionListener(e -> updateTable.run());

  updateTable.run();
  content.revalidate();
  content.repaint();
 }

 private void editHall(HallDto old, Runnable updateTable) {
  JTextField name = new JTextField(
          old == null ? "" : old.getName()
  );

  JTextField seats = new JTextField(
          old == null ? "" : String.valueOf(old.getSeatCount())
  );

  JComboBox<String> type = new JComboBox<>(
          new String[]{"2D", "3D", "IMAX"}
  );

  if (old != null) {
   type.setSelectedItem(old.getType());
  }

  Object[] fields = {
          "Название зала:", name,
          "Количество мест:", seats,
          "Тип зала:", type
  };

  int result = JOptionPane.showConfirmDialog(
          content,
          fields,
          old == null ? "Добавить зал" : "Изменить зал",
          JOptionPane.OK_CANCEL_OPTION
  );

  if (result != JOptionPane.OK_OPTION) {
   return;
  }

  try {
   int seatCount = Integer.parseInt(seats.getText());

   if (seatCount <= 0) {
    throw new IllegalArgumentException(
            "Количество мест должно быть больше нуля."
    );
   }

   HallDto hall = new HallDto(
           old == null ? null : old.getId(),
           name.getText(),
           seatCount,
           (String) type.getSelectedItem()
   );

   service.saveHall(hall);
   updateTable.run();

  } catch (Exception e) {
   error(e);
  }
 }

 private void loadSessions() {
  content.removeAll();

  DefaultTableModel model = new DefaultTableModel(
          new Object[]{"ID", "Постер", "Фильм", "Зал", "Дата и время", "Цена билета"}, 0
  ) {
   @Override
   public boolean isCellEditable(int row, int column) {
    return false;
   }
   @Override
   public Class<?> getColumnClass(int column) {
    if (column == 1) {
     return javax.swing.ImageIcon.class;
    }
    return Object.class;
   }
  };

  JTable table = new JTable(model);
  table.setDefaultRenderer(
          javax.swing.ImageIcon.class,
          new javax.swing.table.DefaultTableCellRenderer() {
           @Override
           public java.awt.Component getTableCellRendererComponent(
                   JTable table, Object value,
                   boolean isSelected, boolean hasFocus,
                   int row, int column) {

            setText("");
            setIcon(value instanceof javax.swing.ImageIcon
                    ? (javax.swing.ImageIcon) value : null);

            setHorizontalAlignment(javax.swing.JLabel.CENTER);

            if (isSelected) {
             setBackground(table.getSelectionBackground());
            } else {
             setBackground(table.getBackground());
            }

            return this;
           }
          }
  );
  table.setRowHeight(85);

  // Скрываем столбец ID, но оставляем его для работы кнопок.
  table.removeColumn(table.getColumnModel().getColumn(0));

  // Настраиваем ширину столбца с постерами.
  table.getColumnModel().getColumn(0).setPreferredWidth(65);
  table.getColumnModel().getColumn(0).setMaxWidth(75);

  Runnable updateTable = () -> {
   try {
    model.setRowCount(0);

    java.util.List<MovieDto> movies = service.findMovies("");

    for (SessionDto session : service.findSessions()) {
     String posterPath = null;

     for (MovieDto movie : movies) {
      if (movie.getId().equals(session.getMovieId())) {
       posterPath = movie.getPosterPath();
       break;
      }
     }

     javax.swing.ImageIcon poster = null;

     if (posterPath != null && !posterPath.trim().isEmpty()) {
      java.io.File file = new java.io.File(posterPath);

      if (file.exists()) {
       javax.swing.ImageIcon original =
               new javax.swing.ImageIcon(posterPath);

       java.awt.Image scaled = original.getImage()
               .getScaledInstance(
                       50, 70,
                       java.awt.Image.SCALE_SMOOTH
               );

       poster = new javax.swing.ImageIcon(scaled);
      }
     }

     model.addRow(new Object[]{
             session.getId(),
             poster,
             session.getMovieTitle(),
             session.getHallName(),
             session.getStartsAt().replace("T", " "),
             session.getTicketPrice()
     });
    }

   } catch (Exception ex) {
    error(ex);
   }
  };

  JButton add = new JButton("Добавить");
  JButton edit = new JButton("Изменить");
  JButton delete = new JButton("Удалить");
  JButton refresh = new JButton("Обновить");

  JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
  buttons.add(add);
  buttons.add(edit);
  buttons.add(delete);
  buttons.add(refresh);

  add.addActionListener(e -> editSession(null, updateTable));

  edit.addActionListener(e -> {
   int row = table.getSelectedRow();

   if (row == -1) {
    JOptionPane.showMessageDialog(content, "Выберите сеанс.");
    return;
   }

   long id = ((Number) model.getValueAt(row, 0)).longValue();

   try {
    SessionDto selected = service.findSessions().stream()
            .filter(s -> s.getId().equals(id))
            .findFirst()
            .orElse(null);

    if (selected != null) {
     editSession(selected, updateTable);
    }
   } catch (Exception ex) {
    error(ex);
   }
  });

  delete.addActionListener(e -> {
   int row = table.getSelectedRow();

   if (row == -1) {
    JOptionPane.showMessageDialog(content, "Выберите сеанс.");
    return;
   }

   long id = ((Number) model.getValueAt(row, 0)).longValue();

   if (JOptionPane.showConfirmDialog(
           content,
           "Удалить выбранный сеанс?",
           "Подтверждение",
           JOptionPane.YES_NO_OPTION
   ) == JOptionPane.YES_OPTION) {
    try {
     service.deleteSession(id);
     updateTable.run();
    } catch (Exception ex) {


     error(ex);
    }
   }
  });

  refresh.addActionListener(e -> updateTable.run());

  content.add(buttons, BorderLayout.NORTH);
  content.add(new JScrollPane(table), BorderLayout.CENTER);

  updateTable.run();

  content.revalidate();
  content.repaint();
 }

 private void loadClients() {
  content.removeAll();

  DefaultTableModel model = new DefaultTableModel(
          new Object[]{"ID", "Постер", "Фильм", "Зал", "Дата и время", "Цена билета"}, 0
  ) {
   @Override
   public boolean isCellEditable(int row, int column) {
    return false;
   }

   @Override
   public Class<?> getColumnClass(int column) {
    if (column == 1) {
     return javax.swing.ImageIcon.class;
    }
    return Object.class;
   }
  };


  JTable table = new JTable(model);

  JScrollPane scroll = new JScrollPane(table);

  JButton add = new JButton("Добавить");
  JButton edit = new JButton("Изменить");
  JButton delete = new JButton("Удалить");
  JButton refresh = new JButton("Обновить");

  JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
  buttons.add(add);
  buttons.add(edit);
  buttons.add(delete);
  buttons.add(refresh);

  Runnable updateTable = () -> {
   try {
    model.setRowCount(0);

    for (ClientDto client : service.findClients()) {
     model.addRow(new Object[]{
             client.getId(),
             client.getFullName(),
             client.getPhone(),
             client.getEmail(),
             client.getBirthDate()
     });
    }
   } catch (Exception ex) {
    error(ex);
   }
  };

  add.addActionListener(e -> editClient(null, updateTable));

  edit.addActionListener(e -> {
   int row = table.getSelectedRow();

   if (row == -1) {
    JOptionPane.showMessageDialog(content, "Выберите клиента.");
    return;
   }

   long id = ((Number) model.getValueAt(row, 0)).longValue();

   try {
    ClientDto selected = service.findClients().stream()
            .filter(c -> c.getId().equals(id))
            .findFirst()
            .orElse(null);

    if (selected != null) {
     editClient(selected, updateTable);
    }
   } catch (Exception ex) {
    error(ex);
   }
  });

  delete.addActionListener(e -> {
   int row = table.getSelectedRow();

   if (row == -1) {
    JOptionPane.showMessageDialog(content, "Выберите клиента.");
    return;
   }

   long id = ((Number) model.getValueAt(row, 0)).longValue();

   if (JOptionPane.showConfirmDialog(
           content,
           "Удалить выбранного клиента?",
           "Подтверждение",
           JOptionPane.YES_NO_OPTION
   ) == JOptionPane.YES_OPTION) {
    try {
     service.deleteClient(id);
     updateTable.run();
    } catch (Exception ex) {
     error(ex);
    }
   }
  });

  refresh.addActionListener(e -> updateTable.run());

  content.add(buttons, BorderLayout.NORTH);
  content.add(scroll, BorderLayout.CENTER);

  updateTable.run();
  content.revalidate();
  content.repaint();
 }

 private void editClient(ClientDto old, Runnable updateTable) {
  JTextField fullName = new JTextField(
          old == null ? "" : old.getFullName()
  );

  JTextField phone = new JTextField(
          old == null ? "" : old.getPhone()
  );

  JTextField email = new JTextField(
          old == null ? "" : old.getEmail()
  );

  JTextField birthDate = new JTextField(
          old == null || old.getBirthDate() == null
                  ? ""
                  : old.getBirthDate().toString()
  );

  Object[] fields = {
          "ФИО:", fullName,
          "Телефон:", phone,
          "Email:", email,
          "Дата рождения (гггг-мм-дд):", birthDate
  };

  int result = JOptionPane.showConfirmDialog(
          content,
          fields,
          old == null ? "Добавить клиента" : "Изменить клиента",
          JOptionPane.OK_CANCEL_OPTION
  );

  if (result != JOptionPane.OK_OPTION) {
   return;
  }

  try {
   String dateText = birthDate.getText().trim();

   ClientDto client = new ClientDto(
           old == null ? null : old.getId(),
           fullName.getText().trim(),
           phone.getText().trim(),
           email.getText().trim(),
           dateText.isEmpty()
                   ? null
                   : dateText
   );

   service.saveClient(client);
   updateTable.run();

  } catch (Exception ex) {
   error(ex);
  }
 }

 private void loadTickets() {
  content.removeAll();

  String[] columns = {
          "ID", "Фильм", "Зал", "Клиент",
          "Дата сеанса", "Место", "Дата покупки",
          "Статус", "Цена"
  };

  DefaultTableModel model = new DefaultTableModel(columns, 0) {
   @Override
   public boolean isCellEditable(int row, int column) {
    return false;
   }
  };

  JTable table = new JTable(model);
  table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
  table.setRowHeight(28);

  Runnable updateTable = () -> {
   try {
    model.setRowCount(0);

    for (TicketDto ticket : service.findTickets()) {
     model.addRow(new Object[]{
             ticket.getId(),
             ticket.getMovieTitle(),
             ticket.getHallName(),
             ticket.getClientName(),
             ticket.getStartsAt(),
             ticket.getSeatNumber(),
             ticket.getPurchaseDate(),
             ticket.getStatus(),
             ticket.getTicketPrice()
     });
    }
   } catch (Exception ex) {
    error(ex);
   }
  };

  JButton add = new JButton("Добавить");
  JButton edit = new JButton("Изменить");
  JButton delete = new JButton("Удалить");
  JButton refresh = new JButton("Обновить");

  add.addActionListener(e -> editTicket(null, updateTable));

  edit.addActionListener(e -> {
   int row = table.getSelectedRow();

   if (row == -1) {
    JOptionPane.showMessageDialog(null, "Выберите билет для изменения.");
    return;
   }

   Long id = Long.valueOf(model.getValueAt(row, 0).toString());

   try {
    TicketDto selected = service.findTickets().stream()
            .filter(t -> t.getId().equals(id))
            .findFirst()
            .orElse(null);

    if (selected == null) {
     JOptionPane.showMessageDialog(null, "Билет не найден.");
     return;
    }

    editTicket(selected, updateTable);
   } catch (Exception ex) {
    error(ex);
   }
  });

  delete.addActionListener(e -> {
   int row = table.getSelectedRow();

   if (row == -1) {
    JOptionPane.showMessageDialog(null, "Выберите билет для удаления.");
    return;
   }

   int answer = JOptionPane.showConfirmDialog(
           null,
           "Удалить выбранный билет?",
           "Подтверждение",
           JOptionPane.YES_NO_OPTION
   );

   if (answer == JOptionPane.YES_OPTION) {
    try {
     long id = Long.parseLong(model.getValueAt(row, 0).toString());
     service.deleteTicket(id);
     updateTable.run();
    } catch (Exception ex) {
     error(ex);
    }
   }
  });

  refresh.addActionListener(e -> updateTable.run());

  JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
  buttons.add(add);
  buttons.add(edit);
  buttons.add(delete);
  buttons.add(refresh);

  content.add(buttons, BorderLayout.NORTH);
  content.add(new JScrollPane(table), BorderLayout.CENTER);

  updateTable.run();

  content.revalidate();
  content.repaint();
 }private void editTicket(TicketDto ticket, Runnable updateTable) {
  try {
   java.util.List<SessionDto> sessions = service.findSessions()
           .stream()
           .filter(s -> java.time.LocalDateTime.parse(s.getStartsAt())
                   .isAfter(java.time.LocalDateTime.now()))
           .collect(java.util.stream.Collectors.toList());
   java.util.List<ClientDto> clients = service.findClients();

   if (sessions.isEmpty()) {
    JOptionPane.showMessageDialog(null, "Сначала добавьте хотя бы один сеанс.");
    return;
   }

   if (clients.isEmpty()) {
    JOptionPane.showMessageDialog(null, "Сначала добавьте хотя бы одного клиента.");
    return;
   }

   JComboBox<SessionDto> sessionBox = new JComboBox<>(
           sessions.toArray(new SessionDto[0])
   );

   sessionBox.setRenderer(new javax.swing.DefaultListCellRenderer() {
    @Override
    public java.awt.Component getListCellRendererComponent(
            javax.swing.JList<?> list, Object value, int index,
            boolean selected, boolean focused) {

     super.getListCellRendererComponent(list, value, index, selected, focused);

     if (value instanceof SessionDto s) {
      setText(s.getMovieTitle() + " | " + s.getHallName()
              + " | " + s.getStartsAt());
     }

     return this;
    }
   });

   JComboBox<ClientDto> clientBox = new JComboBox<>(
           clients.toArray(new ClientDto[0])
   );

   clientBox.setRenderer(new javax.swing.DefaultListCellRenderer() {
    @Override
    public java.awt.Component getListCellRendererComponent(
            javax.swing.JList<?> list, Object value, int index,
            boolean selected, boolean focused) {

     super.getListCellRendererComponent(list, value, index, selected, focused);

     if (value instanceof ClientDto c) {
      setText(c.getFullName());
     }

     return this;
    }
   });

   JTextField seatField = new JTextField(
           ticket == null ? "" : String.valueOf(ticket.getSeatNumber())
   );

   JTextField dateField = new JTextField(
           ticket == null
                   ? java.time.LocalDateTime.now().withNano(0).toString()
                   : ticket.getPurchaseDate()
   );

   JComboBox<String> statusBox = new JComboBox<>(
           new String[]{"Оплачен", "Бронь", "Возврат"}
   );

   if (ticket != null) {
    for (int i = 0; i < sessions.size(); i++) {
     if (sessions.get(i).getId().equals(ticket.getSessionId())) {
      sessionBox.setSelectedIndex(i);
      break;
     }
    }

    for (int i = 0; i < clients.size(); i++) {
     if (clients.get(i).getId().equals(ticket.getClientId())) {
      clientBox.setSelectedIndex(i);
      break;
     }
    }

    statusBox.setSelectedItem(ticket.getStatus());
   }

   JPanel panel = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));

   panel.add(new JLabel("Сеанс:"));
   panel.add(sessionBox);

   panel.add(new JLabel("Клиент:"));
   panel.add(clientBox);

   panel.add(new JLabel("Номер места:"));
   panel.add(seatField);

   panel.add(new JLabel("Дата покупки:"));
   panel.add(dateField);

   panel.add(new JLabel("Статус:"));
   panel.add(statusBox);

   int result = JOptionPane.showConfirmDialog(
           null,
           panel,
           ticket == null ? "Оформление билета" : "Изменение билета",
           JOptionPane.OK_CANCEL_OPTION,
           JOptionPane.PLAIN_MESSAGE
   );

   if (result != JOptionPane.OK_OPTION) {
    return;
   }

   int seatNumber = Integer.parseInt(seatField.getText().trim());

   if (seatNumber <= 0) {
    throw new IllegalArgumentException("Номер места должен быть больше нуля.");
   }

   java.time.LocalDateTime.parse(dateField.getText().trim());

   SessionDto selectedSession = (SessionDto) sessionBox.getSelectedItem();
   ClientDto selectedClient = (ClientDto) clientBox.getSelectedItem();

   TicketDto dto = new TicketDto();

   if (ticket != null) {
    dto.setId(ticket.getId());
   }

   dto.setSessionId(selectedSession.getId());
   dto.setClientId(selectedClient.getId());
   dto.setSeatNumber(seatNumber);
   dto.setPurchaseDate(dateField.getText().trim());
   dto.setStatus((String) statusBox.getSelectedItem());

   service.saveTicket(dto);

   JOptionPane.showMessageDialog(null, "Билет успешно сохранён.");

   updateTable.run();

  } catch (NumberFormatException ex) {
   JOptionPane.showMessageDialog(null, "Введите корректный номер места.");
  } catch (Exception ex) {
   error(ex);
  }
 }
 private void editSession(SessionDto old, Runnable updateTable) {
  JComboBox<MovieDto> movie = new JComboBox<>();
  JComboBox<HallDto> hall = new JComboBox<>();

  try {
   for (MovieDto m : service.findMovies("")) {
    movie.addItem(m);
   }

   for (HallDto h : service.findHalls()) {
    hall.addItem(h);
   }
  } catch (Exception ex) {
   error(ex);
   return;
  }

  JTextField dateTime = new JTextField(
          old == null ? "" : old.getStartsAt().replace("T", " ")
  );

  JTextField price = new JTextField(
          old == null ? "" : old.getTicketPrice().toString()
  );

  if (old != null) {
   for (int i = 0; i < movie.getItemCount(); i++) {
    if (movie.getItemAt(i).getId().equals(old.getMovieId())) {
     movie.setSelectedIndex(i);
     break;
    }
   }

   for (int i = 0; i < hall.getItemCount(); i++) {
    if (hall.getItemAt(i).getId().equals(old.getHallId())) {
     hall.setSelectedIndex(i);
     break;
    }
   }
  }

  Object[] fields = {
          "Фильм:", movie,
          "Зал:", hall,
          "Дата и время (гггг-мм-дд чч:мм):", dateTime,
          "Стоимость билета:", price
  };

  int result = JOptionPane.showConfirmDialog(
          content,
          fields,
          old == null ? "Добавить сеанс" : "Изменить сеанс",
          JOptionPane.OK_CANCEL_OPTION
  );

  if (result != JOptionPane.OK_OPTION) {
   return;
  }

  try {
   MovieDto selectedMovie = (MovieDto) movie.getSelectedItem();
   HallDto selectedHall = (HallDto) hall.getSelectedItem();

   if (selectedMovie == null || selectedHall == null) {
    throw new IllegalArgumentException("Выберите фильм и зал.");
   }

   String startsAt = dateTime.getText().trim().replace(" ", " ");

   java.time.LocalDateTime.parse(startsAt.replace(" ", "T"));

   BigDecimal ticketPrice = new BigDecimal(price.getText().trim());

   if (ticketPrice.compareTo(BigDecimal.ZERO) < 0) {
    throw new IllegalArgumentException("Цена не может быть отрицательной.");
   }

   SessionDto session = new SessionDto(
           old == null ? null : old.getId(),
           selectedMovie.getId(),
           selectedHall.getId(),
           selectedMovie.getTitle(),
           selectedHall.getName(),
           startsAt.replace(" ", "T"),
           ticketPrice
   );

   service.saveSession(session);
   updateTable.run();

  } catch (Exception ex) {
   error(ex);
  }
 }
}