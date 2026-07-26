# Using Loom Inventory Manager

Once the application is running (see [INSTALL.md](INSTALL.md)), open your browser and navigate to the URL displayed in the terminal (default: `http://localhost:8080`).

## Main Interface
The home page presents the inventory dashboard. You will see:
- **Inventory list**: A table or grid of items currently in stock, showing names, quantities, and locations.
- **Adjustments controls**: Buttons or forms to add, remove, or transfer stock.

## Core Features
- **View Inventory**: All items are loaded from the included demo data.
- **Adjust Stock**: Increase or decrease the quantity of an item. The adjustment is recorded and reflected immediately.
- **Light/Dark Mode**: Toggle between light and dark themes using the button (usually in the top-right corner). The preference is saved in your browser.

## Navigation
The interface is a single‑page application (enhanced with JavaScript). All actions happen on the main screen without page reloads.

## Demo Data
The application comes pre‑seeded with sample items and locations. You can start experimenting with adjustments right away.

## API Endpoints
If you prefer to interact programmatically (or inspect the backend), the following REST‑style endpoints are available (typical, based on the routing library):
- `GET /` – serves the main HTML page.
- `GET /api/items` – returns a JSON list of inventory items.
- `POST /api/adjustments` – accepts a JSON body with adjustment data (e.g., `{"item_id":1, "quantity_change":-2, "location":"Warehouse A"}`).

*Note: The exact routes are defined in `src/backend/handler.clj`. The above are representative examples.*

## Customisation
- **Tailwind styles**: Edit `tailwind.config.js` or the source CSS, then recompile.
- **Templates**: Modify UI layout and rendering in `src/backend/templates.clj`.
- **Database**: The file `loom.db` is a SQLite database. You can replace it with your own, but the application will seed it automatically on first run.