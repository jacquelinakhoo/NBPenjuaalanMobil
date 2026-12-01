package penjualanmobil;

import java.awt.Color;
import java.awt.Font;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class MenuBayarCicilan extends javax.swing.JFrame {

    private static final String TABEL = "bayarcicilan";
    private static final String COL_KODE = "KodeCicilan";
    private static final String COL_KREDIT = "KodeKredit";
    private static final String COL_TANGGAL = "TglCicilan";
    private static final String COL_KE = "CicilanKe";
    private static final String COL_JUMLAH = "JumlahCicilan";
    private static final String COL_SISAHARGA = "SisaCicilan";   // holds the remaining PRICE
    private static final String COL_SISAKE = "SisaCicilke";      // holds the remaining INSTALLMENT COUNT

    private DefaultTableModel model = null;
    private PreparedStatement stat;
    private ResultSet rs;
    private boolean isiOtomatis = true;
    Koneksi k = new Koneksi();

    Color vanillaCream = new Color(255, 247, 230);
    Color midnightLagoon = new Color(45, 58, 71);
    Color rosewood = new Color(180, 106, 114);
    Color sageLeaf = new Color(168, 181, 138);
    Color ubahBlue = new Color(160, 200, 255);
    Color lightGrey = new Color(230, 230, 230);

    Font titleFont = new Font("Goudy Old Style", Font.BOLD, 24);
    Font labelFont = new Font("Goudy Old Style", Font.PLAIN, 16);
    Font inputFont = new Font("Bookman Old Style", Font.PLAIN, 14);
    Font buttonFont = new Font("Bookman Old Style", Font.BOLD, 12);

    public MenuBayarCicilan() {
        initComponents();
        applyCustomStyles();
        k.connect();
        ComboKredit();
        Tampiltabel();

        cbKodeKredit.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                if (isiOtomatis && evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
                    hitungOtomatis();
                }
            }
        });

        btnkembali.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnkembaliActionPerformed(evt);
            }
        });

        btntambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btntambahActionPerformed(evt);
            }
        });

        btnubah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnubahActionPerformed(evt);
            }
        });

        btnhapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnhapusActionPerformed(evt);
            }
        });

        tblcicilan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblcicilanMouseClicked(evt);
            }
        });
    }

    class cicilan {
        String kode, kodekredit, tanggal;
        int cicilanke, jumlah, sisaharga, sisacicil;

        public cicilan() throws Exception {
            this.kode = textkodecicilan.getText();
            if (this.kode.isEmpty()) {
                throw new Exception("Kode cicilan harus diisi");
            }

            Object item = cbKodeKredit.getSelectedItem();
            if (item == null) {
                throw new Exception("Pilih kode kredit dulu");
            }
            this.kodekredit = item.toString().split(":")[0];

            Date date = dateTanggal.getDate();
            if (date == null) {
                throw new Exception("Pilih tanggal dulu");
            }
            this.tanggal = new SimpleDateFormat("yyyy-MM-dd").format(date);

            this.cicilanke = Integer.parseInt(textcicilanke.getText());
            this.jumlah = Integer.parseInt(textjumlah.getText());
            this.sisaharga = Integer.parseInt(textsisa.getText());

            PreparedStatement ps = k.getCon().prepareStatement(
                    "select Tenor from kredit where KodeKredit=?");
            ps.setString(1, this.kodekredit);
            ResultSet hasil = ps.executeQuery();
            if (hasil.next()) {
                this.sisacicil = hasil.getInt("Tenor") - this.cicilanke;
            } else {
                throw new Exception("Data kredit tidak ditemukan!");
            }
        }
    }

    public void ComboKredit() {
        cbKodeKredit.removeAllItems();
        try {
            this.stat = k.getCon().prepareStatement(
                    "select KodeKredit, KTP, KodeMobil from kredit");
            this.rs = this.stat.executeQuery();
            while (rs.next()) {
                cbKodeKredit.addItem(rs.getString("KodeKredit") + ":"
                        + rs.getString("KTP") + ":"
                        + rs.getString("KodeMobil"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    private void hitungOtomatis() {
        Object item = cbKodeKredit.getSelectedItem();
        if (item == null) {
            return;
        }
        String kodekredit = item.toString().split(":")[0];
        try {
            PreparedStatement ps = k.getCon().prepareStatement(
                    "select BayarKredit, TotalCicil from kredit where KodeKredit=?");
            ps.setString(1, kodekredit);
            ResultSet hasil = ps.executeQuery();
            if (!hasil.next()) {
                return;
            }
            int jumlah = hasil.getInt("BayarKredit");
            int totalcicil = hasil.getInt("TotalCicil");

            ps = k.getCon().prepareStatement(
                    "select count(*) as total from " + TABEL + " where " + COL_KREDIT + "=?");
            ps.setString(1, kodekredit);
            hasil = ps.executeQuery();
            int cicilanke = 1;
            if (hasil.next()) {
                cicilanke = hasil.getInt("total") + 1;
            }

            textcicilanke.setText(String.valueOf(cicilanke));
            textjumlah.setText(String.valueOf(jumlah));
            textsisa.setText(String.valueOf(totalcicil - (cicilanke * jumlah)));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    public void Tampiltabel() {
        model = new DefaultTableModel();
        model.addColumn("Kode Cicilan");
        model.addColumn("Kode Kredit");
        model.addColumn("Tanggal");
        model.addColumn("Cicilan Ke-");
        model.addColumn("Jumlah Cicilan");
        model.addColumn("Sisa Harga");
        model.addColumn("Sisa Cicilan");
        tblcicilan.setModel(model);

        try {
            this.stat = k.getCon().prepareStatement(
                    "select " + COL_KODE + ", " + COL_KREDIT + ", " + COL_TANGGAL + ", "
                    + COL_KE + ", " + COL_JUMLAH + ", " + COL_SISAHARGA + ", " + COL_SISAKE
                    + " from " + TABEL);
            this.rs = this.stat.executeQuery();
            while (rs.next()) {
                Object[] data = {
                    rs.getString(1),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getInt(4),
                    rs.getInt(5),
                    rs.getInt(6),
                    rs.getInt(7)
                };
                model.addRow(data);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
        textkodecicilan.setText("");
        textcicilanke.setText("");
        textjumlah.setText("");
        textsisa.setText("");
        dateTanggal.setDate(null);
        hitungOtomatis();
    }

    private void btntambahActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            cicilan c = new cicilan();
            this.stat = k.getCon().prepareStatement(
                    "insert into " + TABEL + " (" + COL_KODE + ", " + COL_KREDIT + ", "
                    + COL_TANGGAL + ", " + COL_KE + ", " + COL_JUMLAH + ", "
                    + COL_SISAHARGA + ", " + COL_SISAKE + ") values(?,?,?,?,?,?,?)");
            stat.setString(1, c.kode);
            stat.setString(2, c.kodekredit);
            stat.setString(3, c.tanggal);
            stat.setInt(4, c.cicilanke);
            stat.setInt(5, c.jumlah);
            stat.setInt(6, c.sisaharga);
            stat.setInt(7, c.sisacicil);
            stat.executeUpdate();
            Tampiltabel();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    private void tblcicilanMouseClicked(java.awt.event.MouseEvent evt) {
        int row = tblcicilan.getSelectedRow();
        if (row == -1) {
            return;
        }
        isiOtomatis = false;
        textkodecicilan.setText(model.getValueAt(row, 0).toString());

        String kodekredit = model.getValueAt(row, 1).toString();
        for (int i = 0; i < cbKodeKredit.getItemCount(); i++) {
            if (cbKodeKredit.getItemAt(i).startsWith(kodekredit + ":")) {
                cbKodeKredit.setSelectedIndex(i);
                break;
            }
        }

        try {
            String tanggal = model.getValueAt(row, 2).toString();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date date = sdf.parse(tanggal);
            dateTanggal.setDate(date);
        } catch (Exception e) {
            e.printStackTrace();
        }

        textcicilanke.setText(model.getValueAt(row, 3).toString());
        textjumlah.setText(model.getValueAt(row, 4).toString());
        textsisa.setText(model.getValueAt(row, 5).toString());
        isiOtomatis = true;
    }

    private void btnubahActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            cicilan c = new cicilan();
            this.stat = k.getCon().prepareStatement(
                    "update " + TABEL + " set " + COL_KREDIT + "=?, " + COL_TANGGAL + "=?, "
                    + COL_KE + "=?, " + COL_JUMLAH + "=?, " + COL_SISAHARGA + "=?, "
                    + COL_SISAKE + "=? where " + COL_KODE + "=?");
            stat.setString(1, c.kodekredit);
            stat.setString(2, c.tanggal);
            stat.setInt(3, c.cicilanke);
            stat.setInt(4, c.jumlah);
            stat.setInt(5, c.sisaharga);
            stat.setInt(6, c.sisacicil);
            stat.setString(7, c.kode);
            stat.executeUpdate();
            Tampiltabel();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    private void btnhapusActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            this.stat = k.getCon().prepareStatement(
                    "delete from " + TABEL + " where " + COL_KODE + "=?");
            stat.setString(1, textkodecicilan.getText());
            stat.executeUpdate();
            Tampiltabel();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    private void btnkembaliActionPerformed(java.awt.event.ActionEvent evt) {
        new MenuUtama().setVisible(true);
        this.dispose();
    }

    private void applyCustomStyles() {
        getContentPane().setBackground(vanillaCream);

        jLabel1.setFont(titleFont);
        jLabel1.setForeground(rosewood);
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.JLabel[] labels = {jLabel2, jLabel3, jLabel4, jLabel5, jLabel6, jLabel7};
        for (javax.swing.JLabel lbl : labels) {
            lbl.setFont(labelFont);
            lbl.setForeground(midnightLagoon);
        }

        javax.swing.JTextField[] fields = {textkodecicilan, textcicilanke, textjumlah, textsisa};
        for (javax.swing.JTextField txt : fields) {
            txt.setFont(inputFont);
            txt.setForeground(midnightLagoon);
            txt.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
            ));
        }

        cbKodeKredit.setFont(inputFont);

        dateTanggal.setFont(inputFont);
        dateTanggal.getCalendarButton().setBackground(lightGrey);

        styleButton(btntambah, sageLeaf, Color.WHITE);
        styleButton(btnubah, ubahBlue, Color.WHITE);
        styleButton(btnhapus, rosewood, Color.WHITE);

        btnkembali.setFont(labelFont);
        btnkembali.setForeground(midnightLagoon);
        btnkembali.setBackground(lightGrey);
        btnkembali.setOpaque(true);
        btnkembali.setContentAreaFilled(true);
        btnkembali.setBorderPainted(false);
        btnkembali.setFocusPainted(false);
        btnkembali.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnkembali.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

        tblcicilan.setFont(inputFont);
        tblcicilan.setRowHeight(30);
        tblcicilan.setGridColor(new Color(230, 230, 230));
        tblcicilan.getTableHeader().setFont(labelFont);
        tblcicilan.getTableHeader().setBackground(lightGrey);
        tblcicilan.getTableHeader().setForeground(midnightLagoon);
        jScrollPane1.getViewport().setBackground(vanillaCream);

        javax.swing.table.DefaultTableCellRenderer headerRenderer
                = (javax.swing.table.DefaultTableCellRenderer) tblcicilan.getTableHeader().getDefaultRenderer();
        headerRenderer.setHorizontalAlignment(javax.swing.JLabel.CENTER);
    }

    private void styleButton(javax.swing.JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(buttonFont);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        btnkembali = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        textkodecicilan = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        cbKodeKredit = new javax.swing.JComboBox<>();
        textcicilanke = new javax.swing.JTextField();
        textjumlah = new javax.swing.JTextField();
        textsisa = new javax.swing.JTextField();
        dateTanggal = new com.toedter.calendar.JDateChooser();
        btnubah = new javax.swing.JButton();
        btntambah = new javax.swing.JButton();
        btnhapus = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblcicilan = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        btnkembali.setText("Kembali");
        jLabel1.setText("Menu Bayar Cicilan");
        jLabel2.setText("Kode Cicilan:");
        jLabel3.setText("Kode Kredit:");
        jLabel4.setText("Cicilan ke-:");
        jLabel5.setText("Jumlah Cicilan:");
        jLabel6.setText("Sisa Harga:");
        jLabel7.setText("Tanggal Cicilan:");

        cbKodeKredit.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Item 1", "Item 2"}));

        btnubah.setText("Ubah");
        btntambah.setText("Tambah");
        btnhapus.setText("Hapus");

        tblcicilan.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{{null, null, null, null}, {null, null, null, null}},
                new String[]{"Title 1", "Title 2", "Title 3", "Title 4"}
        ));
        jScrollPane1.setViewportView(tblcicilan);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(layout.createSequentialGroup()
                                                .addComponent(btnkembali)
                                                .addGap(18, 18, 18)
                                                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addGap(58, 58, 58))
                                        .addGroup(layout.createSequentialGroup()
                                                .addGap(16, 16, 16)
                                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 550, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                                                .addGroup(layout.createSequentialGroup()
                                                                        .addComponent(btntambah, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                                        .addComponent(btnubah, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                        .addGap(42, 42, 42)
                                                                        .addComponent(btnhapus, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                                .addGroup(layout.createSequentialGroup()
                                                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                                                .addComponent(jLabel3).addComponent(jLabel2).addComponent(jLabel4).addComponent(jLabel5).addComponent(jLabel6).addComponent(jLabel7))
                                                                        .addGap(28, 28, 28)
                                                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                                                                .addComponent(cbKodeKredit, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                                                .addComponent(dateTanggal, javax.swing.GroupLayout.DEFAULT_SIZE, 380, Short.MAX_VALUE)
                                                                                .addComponent(textkodecicilan, javax.swing.GroupLayout.Alignment.LEADING)
                                                                                .addComponent(textcicilanke, javax.swing.GroupLayout.Alignment.LEADING)
                                                                                .addComponent(textjumlah, javax.swing.GroupLayout.Alignment.LEADING)
                                                                                .addComponent(textsisa, javax.swing.GroupLayout.Alignment.LEADING)))))))
                                .addGap(22, 22, 22))
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(layout.createSequentialGroup().addComponent(btnkembali).addGap(39, 39, 39))
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(18, 18, 18)))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel2).addComponent(textkodecicilan, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel3).addComponent(cbKodeKredit, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel4).addComponent(textcicilanke, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel5).addComponent(textjumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel6).addComponent(textsisa, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel7).addComponent(dateTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(btntambah, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btnhapus, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btnubah, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 207, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(50, Short.MAX_VALUE))
        );
        pack();
    }

    public static void main(String args[]) {
        try {
            javax.swing.UIManager.setLookAndFeel(
                    javax.swing.UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ex) {
        }
        java.awt.EventQueue.invokeLater(() -> new MenuBayarCicilan().setVisible(true));
    }

    private javax.swing.JButton btnhapus, btnkembali, btntambah, btnubah;
    private javax.swing.JComboBox<String> cbKodeKredit;
    private com.toedter.calendar.JDateChooser dateTanggal;
    private javax.swing.JLabel jLabel1, jLabel2, jLabel3, jLabel4, jLabel5, jLabel6, jLabel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblcicilan;
    private javax.swing.JTextField textcicilanke, textjumlah, textkodecicilan, textsisa;
}