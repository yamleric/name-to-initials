package com.sg1.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.List;

import com.sg1.logic.NameConverter;
import com.sg1.io.NameProcessor;

public class NameLowercaseApp extends JFrame {
    private JTextArea textArea;
    private List<String> names;

    public NameLowercaseApp() {
        setTitle("中文姓名缩写工具");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        JButton btnLoad = new JButton("选择Excel文件");
        JButton btnPreview = new JButton("预览");
        JButton btnExportTxt = new JButton("导出TXT");
        JButton btnExportExcel = new JButton("导出Excel");
        panel.add(btnLoad);
        panel.add(btnPreview);
        panel.add(btnExportTxt);
        panel.add(btnExportExcel);

        textArea = new JTextArea();
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);

        add(panel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        btnLoad.addActionListener(this::loadExcel);
        btnPreview.addActionListener(this::preview);
        btnExportTxt.addActionListener(this::exportTxt);
        btnExportExcel.addActionListener(this::exportExcel);
    }

    private void loadExcel(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                names = NameProcessor.readNamesFromExcel(file);
                JOptionPane.showMessageDialog(this, "读取完成，共 " + names.size() + " 个名字");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "读取失败: " + ex.getMessage());
            }
        }
    }

    private void preview(ActionEvent e) {
        if (names == null || names.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先载入Excel文件");
            return;
        }
        textArea.setText("");
        for (String name : names) {
            textArea.append(NameConverter.toShortPinyin(name) + ",1=" + name  + "\n");
        }
    }

    private void exportTxt(ActionEvent e) {
        if (names == null || names.isEmpty()) {
            JOptionPane.showMessageDialog(this, "没有数据可以导出");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("output.txt"));
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                NameProcessor.writeToTxt(names, chooser.getSelectedFile());
                JOptionPane.showMessageDialog(this, "TXT 导出成功！");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "导出失败: " + ex.getMessage());
            }
        }
    }

    private void exportExcel(ActionEvent e) {
        if (names == null || names.isEmpty()) {
            JOptionPane.showMessageDialog(this, "没有数据可以导出");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("output.xlsx"));
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                NameProcessor.writeToExcel(names, chooser.getSelectedFile());
                JOptionPane.showMessageDialog(this, "Excel 导出成功！");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "导出失败: " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new NameLowercaseApp().setVisible(true));
    }
}
