package com.example.catatanmeeting.util;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import androidx.core.content.FileProvider;
import com.example.catatanmeeting.data.ActionItem;
import com.example.catatanmeeting.data.Meeting;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PdfExporter {

    private static final int PAGE_WIDTH = 595;  // A4 approx at 72dpi
    private static final int PAGE_HEIGHT = 842;
    private static final int MARGIN = 40;
    private static final int LINE_HEIGHT = 18;

    public static Uri exportToPdf(Context context, Meeting meeting) throws Exception {
        PdfDocument document = new PdfDocument();

        Paint titlePaint = new Paint();
        titlePaint.setColor(Color.parseColor("#1A237E"));
        titlePaint.setTextSize(20f);
        titlePaint.setFakeBoldText(true);
        titlePaint.setAntiAlias(true);

        Paint headerPaint = new Paint();
        headerPaint.setColor(Color.parseColor("#3949AB"));
        headerPaint.setTextSize(13f);
        headerPaint.setFakeBoldText(true);
        headerPaint.setAntiAlias(true);

        Paint bodyPaint = new Paint();
        bodyPaint.setColor(Color.DKGRAY);
        bodyPaint.setTextSize(12f);
        bodyPaint.setAntiAlias(true);

        Paint linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#E0E0E0"));
        linePaint.setStrokeWidth(1f);

        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy • HH:mm", new Locale("id", "ID"));
        java.util.ArrayList<String> lines = new java.util.ArrayList<>();
        lines.add("##Judul");
        lines.addAll(wrapLines(meeting.getTitle(), bodyPaint, PAGE_WIDTH - 2 * MARGIN));
        lines.add("##Waktu");
        lines.addAll(wrapLines(sdf.format(new Date(meeting.getDateTime())), bodyPaint, PAGE_WIDTH - 2 * MARGIN));
        lines.add("##Status");
        lines.addAll(wrapLines(meeting.getStatus(), bodyPaint, PAGE_WIDTH - 2 * MARGIN));

        String participants = meeting.getParticipants();
        if (participants == null || participants.isEmpty()) participants = "-";
        lines.add("##Peserta");
        lines.addAll(wrapLines(participants, bodyPaint, PAGE_WIDTH - 2 * MARGIN));
        lines.add("##Poin Pembahasan");
        String discussion = meeting.getDiscussionPoints();
        if (discussion == null || discussion.isEmpty()) discussion = "-";
        lines.addAll(wrapLines(discussion, bodyPaint, PAGE_WIDTH - 2 * MARGIN));
        lines.add("##Action Items");

        List<ActionItem> items = meeting.getActionItems();
        if (items == null || items.isEmpty()) {
            lines.add("- Tidak ada action item");
        } else {
            for (ActionItem item : items) {
                String mark = item.isDone() ? "[✓] " : "[ ] ";
                String line = mark + (item.getText() != null ? item.getText() : "");
                lines.addAll(wrapLines(line, bodyPaint, PAGE_WIDTH - 2 * MARGIN));
            }
        }

        Paint footerPaint = new Paint();
        footerPaint.setColor(Color.GRAY);
        footerPaint.setTextSize(9f);
        footerPaint.setAntiAlias(true);
        String footer = "Diekspor dari Catatan Meeting • " +
                new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        int pageNumber = 1;
        int lineIndex = 0;
        while (lineIndex < lines.size()) {
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(
                    PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();
            float y = MARGIN + 10;

            canvas.drawText("CATATAN MEETING", MARGIN, y, titlePaint);
            y += 28;
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint);
            y += 24;

            while (lineIndex < lines.size() && y < PAGE_HEIGHT - MARGIN - 55) {
                String line = lines.get(lineIndex++);
                if (line.startsWith("##")) {
                    y += 6;
                    canvas.drawText(line.substring(2), MARGIN, y, headerPaint);
                    y += LINE_HEIGHT + 4;
                } else {
                    canvas.drawText(line, MARGIN, y, bodyPaint);
                    y += LINE_HEIGHT;
                }
            }

            canvas.drawText(footer + " • Halaman " + pageNumber,
                    MARGIN, PAGE_HEIGHT - 24, footerPaint);
            document.finishPage(page);
            pageNumber++;
        }

        // Save file
        File dir = new File(context.getCacheDir(), "pdfs");
        if (!dir.exists()) dir.mkdirs();

        String safeTitle = meeting.getTitle() != null
                ? meeting.getTitle().replaceAll("[^a-zA-Z0-9-_]", "_")
                : "meeting";
        if (safeTitle.length() > 40) safeTitle = safeTitle.substring(0, 40);
        File file = new File(dir, "Catatan_" + safeTitle + "_" + meeting.getId() + ".pdf");

        try (FileOutputStream fos = new FileOutputStream(file)) {
            document.writeTo(fos);
        }
        document.close();

        return FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                file
        );
    }

    private static java.util.ArrayList<String> wrapLines(String text, Paint paint, float maxWidth) {
        java.util.ArrayList<String> result = new java.util.ArrayList<>();
        if (text == null) text = "";
        for (String paragraph : text.split("\n")) {
            if (paragraph.isEmpty()) {
                result.add("");
                continue;
            }
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.split("\\s+")) {
                String test = line.length() == 0 ? word : line + " " + word;
                if (paint.measureText(test) > maxWidth && line.length() > 0) {
                    result.add(line.toString());
                    line = new StringBuilder(word);
                } else {
                    if (line.length() > 0) line.append(" ");
                    line.append(word);
                }
            }
            if (line.length() > 0) result.add(line.toString());
        }
        return result;
    }

    private static float drawSection(Canvas canvas, String label, String value,
                                     Paint headerPaint, Paint bodyPaint, float y) {
        canvas.drawText(label, MARGIN, y, headerPaint);
        y += LINE_HEIGHT;
        y = drawWrappedText(canvas, value != null ? value : "-", bodyPaint, y, PAGE_WIDTH - 2 * MARGIN);
        return y + 10;
    }

    private static float drawWrappedText(Canvas canvas, String text, Paint paint, float y, float maxWidth) {
        if (text == null) text = "";
        String[] paragraphs = text.split("\n");
        for (String para : paragraphs) {
            if (para.isEmpty()) {
                y += LINE_HEIGHT;
                continue;
            }
            // simple word wrap
            String[] words = para.split("\\s+");
            StringBuilder line = new StringBuilder();
            for (String word : words) {
                String test = line.length() == 0 ? word : line + " " + word;
                if (paint.measureText(test) > maxWidth && line.length() > 0) {
                    canvas.drawText(line.toString(), MARGIN, y, paint);
                    y += LINE_HEIGHT;
                    line = new StringBuilder(word);
                } else {
                    if (line.length() > 0) line.append(" ");
                    line.append(word);
                }
            }
            if (line.length() > 0) {
                canvas.drawText(line.toString(), MARGIN, y, paint);
                y += LINE_HEIGHT;
            }
        }
        return y;
    }
}
