package servicos;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;

public class RelatorioDinamicoIA {

    public static void gerarEAbrirPdf(ResultSet rs) throws Exception {
        ResultSetMetaData rsmd = rs.getMetaData();
        int colCount = rsmd.getColumnCount();
        
        int printWidth = 802; 
        int colWidth = printWidth / colCount; 
        
        // 1. MAPEAR OS NOMES DAS COLUNAS SEGURAMENTE
        List<String> fieldNames = new ArrayList<>();
        Set<String> colunasAdicionadas = new HashSet<>();
        for (int i = 1; i <= colCount; i++) {
            String colName = rsmd.getColumnLabel(i);
            if (colunasAdicionadas.contains(colName)) {
                colName = colName + "_" + i; // Evita duplicidade
            }
            colunasAdicionadas.add(colName);
            fieldNames.add(colName);
        }

        // 2. EXTRAIR DADOS DO BANCO MANUALMENTE (Resolve o erro do nome_5)
        List<Map<String, ?>> dados = new ArrayList<>(); // <--- NOVA LINHA CORRIGIDA
        while (rs.next()) {
            Map<String, Object> linha = new HashMap<>();
            for (int i = 1; i <= colCount; i++) {
                linha.put(fieldNames.get(i - 1), rs.getObject(i));
            }
            dados.add(linha);
        }
        
        // 3. MONTAR O XML DO RELATÓRIO
        StringBuilder jrxml = new StringBuilder();
        jrxml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        jrxml.append("<jasperReport name=\"RelatorioDinamico\" orientation=\"Landscape\" pageWidth=\"842\" pageHeight=\"595\" columnWidth=\"802\" leftMargin=\"20\" rightMargin=\"20\" topMargin=\"20\" bottomMargin=\"20\">\n");
        
        for (String colName : fieldNames) {
            jrxml.append("<field name=\"").append(colName).append("\" class=\"java.lang.Object\"/>\n");
        }
        
        jrxml.append("<title><band height=\"50\">\n");
        jrxml.append("<staticText><reportElement x=\"0\" y=\"0\" width=\"802\" height=\"40\"/>\n");
        jrxml.append("<textElement textAlignment=\"Center\" verticalAlignment=\"Middle\"><font size=\"18\" isBold=\"true\"/></textElement>\n");
        jrxml.append("<text><![CDATA[LC SISTEMAS - RELATÓRIO DINÂMICO]]></text></staticText>\n");
        jrxml.append("</band></title>\n");
        
        jrxml.append("<columnHeader><band height=\"25\">\n");
        for (int i = 0; i < fieldNames.size(); i++) {
            String colName = fieldNames.get(i);
            int x = i * colWidth;
            
            jrxml.append("<staticText>\n");
            jrxml.append("<reportElement mode=\"Opaque\" backcolor=\"#003366\" forecolor=\"#FFFFFF\" x=\"").append(x).append("\" y=\"0\" width=\"").append(colWidth).append("\" height=\"25\"/>\n");
            jrxml.append("<box leftPadding=\"5\"><pen lineWidth=\"0.5\" lineColor=\"#FFFFFF\"/></box>\n");
            jrxml.append("<textElement verticalAlignment=\"Middle\"><font size=\"9\" isBold=\"true\"/></textElement>\n");
            
            // Usamos o nome original do banco (sem o _5) para ficar bonito no cabeçalho azul
            String cabecalho = rsmd.getColumnLabel(i + 1).toUpperCase();
            jrxml.append("<text><![CDATA[").append(cabecalho).append("]]></text>\n");
            jrxml.append("</staticText>\n");
        }
        jrxml.append("</band></columnHeader>\n");
        
        jrxml.append("<detail><band height=\"20\">\n");
        for (int i = 0; i < fieldNames.size(); i++) {
            String colName = fieldNames.get(i);
            int x = i * colWidth;
            
            jrxml.append("<textField isStretchWithOverflow=\"true\" isBlankWhenNull=\"true\">\n");
            jrxml.append("<reportElement x=\"").append(x).append("\" y=\"0\" width=\"").append(colWidth).append("\" height=\"20\" stretchType=\"RelativeToTallestObject\"/>\n");
            jrxml.append("<box leftPadding=\"5\"><pen lineWidth=\"0.5\" lineColor=\"#CCCCCC\"/></box>\n");
            jrxml.append("<textElement verticalAlignment=\"Middle\"><font size=\"8\"/></textElement>\n");
            jrxml.append("<textFieldExpression><![CDATA[$F{").append(colName).append("} != null ? String.valueOf($F{").append(colName).append("}) : \"-\"]]></textFieldExpression>\n");
            jrxml.append("</textField>\n");
        }
        jrxml.append("</band></detail>\n");
        
        jrxml.append("</jasperReport>");
        
        ByteArrayInputStream is = new ByteArrayInputStream(jrxml.toString().getBytes("UTF-8"));
        JasperReport relatorio = JasperCompileManager.compileReport(is);
        
        // --- O PULO DO GATO ---
        // Passamos a nossa Lista com os dados mastigados, em vez de passar o ResultSet puro
        JRMapCollectionDataSource dataSource = new JRMapCollectionDataSource(dados);
        JasperPrint jp = JasperFillManager.fillReport(relatorio, new HashMap<String, Object>(), dataSource);
        
        net.sf.jasperreports.view.JasperViewer.viewReport(jp, false);
    }
}