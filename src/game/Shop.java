package game;

import model.characters.Character;
import model.exceptions.InvalidActionException;
import model.items.*;
import model.exceptions.InventoryFullException;
import model.exceptions.ItemNotFoundException;
import model.exceptions.InsufficientGoldException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * מחלקה המייצגת חנות במשחק.
 * מאפשרת קנייה ומכירה של פריטים.
 */
public class Shop {
    
    private String name;
    private ArrayList<Item> inventory;
    private HashMap<String, Integer> stock; // מיפוי שם פריט לכמות במלאי
    
    public Shop(String name) {
        this.name = name;
        this.inventory = new ArrayList<>();
        this.stock = new HashMap<>();
    }
    
    // ============================================================
    // TODO: ניהול מלאי החנות
    // ============================================================
    
    /**
     * TODO: מימוש addItemToShop
     * מוסיף פריט לחנות עם כמות מסוימת.
     * 
     * @param item הפריט להוספה
     * @param quantity הכמות
     */
    public void addItemToShop(Item item, int quantity) {
        // TODO: Implement this method
        // 1. הוסף את הפריט ל-inventory (אם לא קיים)
        // 2. עדכן את הכמות ב-stock (הוסף לכמות הקיימת או צור חדש)
        inventory.add(item);
        stock.put(item.getName(), getItemStock(item.getName())+quantity);
    }
    
    /**
     * TODO: מימוש getAvailableItems
     * מחזיר רשימה של כל הפריטים הזמינים (שיש מהם במלאי).
     * 
     * @return רשימת פריטים זמינים
     */
    public ArrayList<Item> getAvailableItems() {
        ArrayList<Item> Stoked=new ArrayList<>();
        for (Item item: inventory) {
            if (stock.get(item.getName())>0){
                Stoked.add(item);
            }
        }
        return Stoked;
    }
    
    /**
     * TODO: מימוש getItemsByCategory
     * מחזיר פריטים לפי קטגוריה (Weapon, Armor, Potion).
     * השתמש ב-instanceof.
     * 
     * @param category שם הקטגוריה ("weapon", "armor", "potion")
     * @return רשימת פריטים מהקטגוריה
     */
    public ArrayList<Item> getItemsByCategory(String category) {
        ArrayList<Item> result = new ArrayList<>();
        for (Item item : getAvailableItems()) {
            switch (category.toLowerCase()) {
                case "weapon":
                    if (item instanceof Weapon) result.add(item);
                    break;
                case "armor":
                    if (item instanceof Armor) result.add(item);
                    break;
                case "potion":
                    if (item instanceof Potion) result.add(item);
                    break;
            }
        }
        return result;
    }
    
    // ============================================================
    // TODO: קנייה ומכירה
    // ============================================================
    
    /**
     * TODO: מימוש buyItem
     * השחקן קונה פריט מהחנות.
     * 
     * @param customer השחקן הקונה
     * @param itemName שם הפריט לקנייה
     * @return הפריט שנקנה
     * @throws ItemNotFoundException אם הפריט לא קיים בחנות
     * @throws InsufficientGoldException אם אין מספיק זהב
     * @throws InventoryFullException אם המלאי של השחקן מלא
     */
    public Item buyItem(Character customer, String itemName) 
            throws ItemNotFoundException, InsufficientGoldException, 
                   InventoryFullException {
        // TODO: Implement this method
        for (Item item:inventory){
            if (item.getName().equals(itemName)){
                if (stock.get(itemName)==0){
                   throw new ItemNotFoundException(itemName);
                }
                if (!customer.spendGold(item.getBuyPrice())){
                    throw new InsufficientGoldException(item.getBuyPrice(), customer.getGold());
                }
                if (customer.getInventorySize()==customer.getMaxInventorySize()){
                    throw new InventoryFullException(itemName,customer.getMaxInventorySize());
                }
                customer.spendGold(item.getBuyPrice());
                customer.addItem(item);
                stock.put(itemName,stock.get(itemName)-1);
                return item;
            }
        }

        // 1. חפש את הפריט ב-inventory לפי שם
        // 2. בדוק שיש מלאי (stock > 0)
        // 3. בדוק שיש לשחקן מספיק זהב
        // 4. בדוק שיש מקום במלאי של השחקן
        // 5. בצע את העסקה: הורד זהב, הוסף פריט לשחקן, הפחת מלאי
        throw new ItemNotFoundException(itemName);
    }
    
    /**
     * TODO: מימוש sellItem
     * השחקן מוכר פריט לחנות.
     * 
     * @param seller השחקן המוכר
     * @param itemName שם הפריט למכירה
     * @return כמות הזהב שהתקבלה
     * @throws ItemNotFoundException אם הפריט לא נמצא במלאי השחקן
//     * @throws InvalidActionException אם הפריט לא ניתן למכירה
     */
    public int sellItem(Character seller, String itemName) 
            throws ItemNotFoundException {
        for (Item item:seller.getInventory()){
            if (item.getName().equals(itemName)){
                if (item.isSellable()){
                    seller.getInventory().remove(item);
                    seller.addGold(item.getSellPrice());
                    addItemToShop(item,1);
                    return item.getSellPrice();
                }
//                else {
//                     throw new InvalidActionException("Sell","Unselleble");
//                }

            }
        }
        throw new ItemNotFoundException(itemName);
        // TODO: Implement this method
        // 1. חפש את הפריט במלאי השחקן
        // 2. בדוק שהפריט ניתן למכירה (isSellable)
        // 3. הסר מהשחקן והוסף לחנות
        // 4. תן לשחקן את הזהב (getSellPrice)

    }
    
    /**
     * TODO: מימוש getItemStock
     * מחזיר את כמות המלאי של פריט מסוים.
     * 
     * @param itemName שם הפריט
     * @return הכמות במלאי, או 0 אם לא קיים
     */
    public int getItemStock(String itemName) {
        if (stock.get(itemName)==null){
            return 0;
        }
        else{
            return stock.get(itemName);
        }
    }
    
    /**
     * TODO: מימוש getTotalValue
     * מחשב את הערך הכולל של כל הפריטים בחנות.
     * 
     * @return הערך הכולל
     */
    public int getTotalValue() {
        int sum=0;
        for (Item item:inventory){
            sum+=item.getBuyPrice()*getItemStock(item.getName());
        }
        return sum;
    }
    
    // ============================================================
    // TODO: דוחות (שימוש ב-HashMap)
    // ============================================================
    
    /**
     * TODO: מימוש getInventoryReport
     * מחזיר HashMap עם דוח מלאי: שם פריט -> מידע (מחיר וכמות).
     * 
     * @return HashMap של (String -> String) בפורמט "Price: X, Stock: Y"
     */
    public HashMap<String, String> getInventoryReport() {
        HashMap<String, String> hash=new HashMap<>();
        for (Item item:inventory){
            hash.put("Price: "+item.getBuyPrice(),"Stock: "+getItemStock(item.getName()));
        }
        return hash;
    }
    
    /**
     * TODO: מימוש getPriceComparison
     * משווה מחירים בין קנייה למכירה.
     * 
     * @return HashMap של (String -> int[]) כאשר [0]=buyPrice, [1]=sellPrice
     */
    public HashMap<String, int[]> getPriceComparison() {
        HashMap<String, int[]> hash=new HashMap<>();
        int[] Prices=new int[2];
        for (Item item:inventory){
            Prices[0]=item.getBuyPrice();
            Prices[1]=item.getSellPrice();
            hash.put(item.getName(),Prices);
        }
        return hash;
    }
    
    // Getters
    public String getName() {
        return name;
    }
    
    public int getUniqueItemCount() {
        return inventory.size();
    }
    
    public int getTotalItemCount() {
        int total = 0;
        for (int count : stock.values()) {
            total += count;
        }
        return total;
    }
    
    @Override
    public String toString() {
        return String.format("Shop: %s | Items: %d unique, %d total",
            name, getUniqueItemCount(), getTotalItemCount());
    }
}
