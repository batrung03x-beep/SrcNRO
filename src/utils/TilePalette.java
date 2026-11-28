package utils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tile Palette - Hiển thị và chọn tile từ tile set
 * @Author: Ngô Quốc Linh-BriarDev
 * @Zalo: 0357817053
 */
public class TilePalette extends JPanel {
    
    private static final int TILE_SIZE = 32;
    private static final int PALETTE_WIDTH = 8;
    private static final int PALETTE_HEIGHT = 16;
    
    private List<TileInfo> tiles;
    private int selectedTile = 0;
    private TilePaletteListener listener;
    
    public interface TilePaletteListener {
        void onTileSelected(int tileId);
    }
    
    public static class TileInfo {
        public int id;
        public String name;
        public Color color;
        public BufferedImage image;
        
        public TileInfo(int id, String name, Color color) {
            this.id = id;
            this.name = name;
            this.color = color;
        }
    }
    
    public TilePalette() {
        initTiles();
        setupUI();
    }
    
    private void initTiles() {
        tiles = new ArrayList<>();
        
        // Add basic tiles
        tiles.add(new TileInfo(0, "Empty", Color.WHITE));
        tiles.add(new TileInfo(1, "Grass", Color.GREEN));
        tiles.add(new TileInfo(2, "Top", new Color(139, 69, 19)));
        tiles.add(new TileInfo(3, "Stone", Color.GRAY));
        tiles.add(new TileInfo(4, "Water", Color.BLUE));
        tiles.add(new TileInfo(5, "Sand", Color.YELLOW));
        tiles.add(new TileInfo(6, "Dirt", new Color(139, 69, 19)));
        tiles.add(new TileInfo(7, "Rock", new Color(105, 105, 105)));
        tiles.add(new TileInfo(8, "Tree", new Color(34, 139, 34)));
        tiles.add(new TileInfo(9, "Bush", new Color(0, 100, 0)));
        tiles.add(new TileInfo(10, "Flower", new Color(255, 20, 147)));
        tiles.add(new TileInfo(11, "Bridge", new Color(160, 82, 45)));
        tiles.add(new TileInfo(12, "Door", new Color(139, 69, 19)));
        tiles.add(new TileInfo(13, "Window", new Color(135, 206, 235)));
        tiles.add(new TileInfo(14, "Wall", new Color(128, 128, 128)));
        tiles.add(new TileInfo(15, "Floor", new Color(210, 180, 140)));
        
        // Add more tiles with generated colors
        for (int i = 16; i < 128; i++) {
            Color color = new Color(
                100 + (i * 20) % 155,
                100 + (i * 30) % 155,
                100 + (i * 40) % 155
            );
            tiles.add(new TileInfo(i, "Tile " + i, color));
        }
    }
    
    private void setupUI() {
        setPreferredSize(new Dimension(PALETTE_WIDTH * TILE_SIZE + 20, PALETTE_HEIGHT * TILE_SIZE + 40));
        setBorder(BorderFactory.createTitledBorder("Tile Palette"));
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleTileClick(e.getPoint());
            }
        });
    }
    
    private void handleTileClick(Point p) {
        int x = (p.x - 10) / TILE_SIZE;
        int y = (p.y - 20) / TILE_SIZE;
        
        if (x >= 0 && x < PALETTE_WIDTH && y >= 0 && y < PALETTE_HEIGHT) {
            int index = y * PALETTE_WIDTH + x;
            if (index < tiles.size()) {
                selectedTile = tiles.get(index).id;
                if (listener != null) {
                    listener.onTileSelected(selectedTile);
                }
                repaint();
            }
        }
    }
    
    public void setListener(TilePaletteListener listener) {
        this.listener = listener;
    }
    
    public int getSelectedTile() {
        return selectedTile;
    }
    
    public void setSelectedTile(int tileId) {
        this.selectedTile = tileId;
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw tiles
        for (int i = 0; i < tiles.size(); i++) {
            int x = (i % PALETTE_WIDTH) * TILE_SIZE + 10;
            int y = (i / PALETTE_WIDTH) * TILE_SIZE + 20;
            
            TileInfo tile = tiles.get(i);
            
            // Draw tile background
            if (tile.id == selectedTile) {
                g2d.setColor(Color.RED);
                g2d.fillRect(x - 2, y - 2, TILE_SIZE + 4, TILE_SIZE + 4);
            }
            
            g2d.setColor(tile.color);
            g2d.fillRect(x, y, TILE_SIZE, TILE_SIZE);
            
            // Draw border
            g2d.setColor(Color.BLACK);
            g2d.drawRect(x, y, TILE_SIZE, TILE_SIZE);
            
            // Draw tile number
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.PLAIN, 8));
            String tileText = String.valueOf(tile.id);
            FontMetrics fm = g2d.getFontMetrics();
            int textX = x + (TILE_SIZE - fm.stringWidth(tileText)) / 2;
            int textY = y + (TILE_SIZE + fm.getAscent()) / 2;
            g2d.drawString(tileText, textX, textY);
        }
        
        // Draw scroll indicator if needed
        if (tiles.size() > PALETTE_WIDTH * PALETTE_HEIGHT) {
            g2d.setColor(Color.GRAY);
            g2d.drawString("Scroll for more tiles", 10, getHeight() - 10);
        }
    }
    
    public void loadTileSet(String tileSetPath) {
        try {
            // Load tile set from file
            File tileSetFile = new File(tileSetPath);
            if (tileSetFile.exists()) {
                // Parse tile set file and load tiles
                // This would read the tile_set_info file
                System.out.println("Loading tile set from: " + tileSetPath);
            }
        } catch (Exception e) {
            System.err.println("Error loading tile set: " + e.getMessage());
        }
    }
    
    public void saveTileSet(String tileSetPath) {
        try {
            // Save current tile set to file
            System.out.println("Saving tile set to: " + tileSetPath);
        } catch (Exception e) {
            System.err.println("Error saving tile set: " + e.getMessage());
        }
    }
} 