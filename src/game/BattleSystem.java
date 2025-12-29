package game;

import model.characters.Character;
import model.items.Item;
import model.items.Potion;
import model.exceptions.InvalidActionException;
import model.exceptions.ItemNotFoundException;
import java.util.*;

/**
 * מערכת הקרב של המשחק.
 * משתמשת ב-Queue לניהול תור הפעולות.
 */
public class BattleSystem {
    
    private Character player;
    private Character enemy;
    private Queue<BattleAction> actionQueue;
    private ArrayList<String> battleLog;
    private boolean battleEnded;
    private Character winner;
    
    public BattleSystem(Character player, Character enemy) {
        this.player = player;
        this.enemy = enemy;
        this.actionQueue = new LinkedList<>();
        this.battleLog = new ArrayList<>();
        this.battleEnded = false;
        this.winner = null;
        
        logMessage("Battle started: " + player.getName() + " vs " + enemy.getName());
    }
    
    // ============================================================
    // TODO: ניהול תור פעולות (Queue Management)
    // ============================================================
    
    /**
     * TODO: מימוש queueAction
     * מוסיף פעולה לתור הפעולות.
     * 
     * @param action הפעולה להוספה
     * @throws InvalidActionException אם הקרב כבר הסתיים
     */
    public void queueAction(BattleAction action) throws InvalidActionException {
        if (battleEnded){
            throw new UnsupportedOperationException("The fight is over action cancelled");
        }
        actionQueue.add(action);
    }

    /**
     * TODO: מימוש queuePlayerAction
     * יוצר ומוסיף פעולה של השחקן.
     *
     * @param actionType סוג הפעולה
     * @throws InvalidActionException אם הקרב הסתיים
     */
    public void queuePlayerAction(BattleAction.ActionType actionType)
            throws InvalidActionException {
        // TODO: Implement this method
        if (battleEnded){
            throw new UnsupportedOperationException("The fight is over action cancelled");
        }
        queueAction(new BattleAction(getPlayer(),getEnemy(),actionType));
    }

    /**
     * TODO: מימוש queuePlayerItemAction
     * יוצר ומוסיף פעולה של שימוש בפריט.
     *
     * @param itemName שם הפריט
     * @throws InvalidActionException אם הקרב הסתיים
     */
    public void queuePlayerItemAction(String itemName) throws InvalidActionException {
        if (battleEnded){
            throw new UnsupportedOperationException("The fight is over action cancelled");
        }
        queueAction(new BattleAction(getPlayer(),getEnemy(),BattleAction.ActionType.USE_ITEM,itemName));
    }
    
    /**
     * TODO: מימוש generateEnemyAction
     * יוצר פעולה אקראית לאויב (AI פשוט).
     * - 60% התקפה רגילה
     * - 25% יכולת מיוחדת
     * - 15% הגנה
     * 
     * @return פעולת האויב
     */
    public BattleAction generateEnemyAction() {

        Random rnd=new Random();
        int P= rnd.nextInt(0,100);
        if (P<15){
            return new BattleAction(getPlayer(),getEnemy(),BattleAction.ActionType.DEFEND);
        }
        else if (P>40) {
            return new BattleAction(getPlayer(),getEnemy(),BattleAction.ActionType.ATTACK);
        }
       else{
           return new BattleAction(getPlayer(),getEnemy(),BattleAction.ActionType.SPECIAL);
        }

    }
    
    /**
     * TODO: מימוש processNextAction
     * מבצע את הפעולה הבאה בתור.
     * 
     * @return תיאור מה קרה, או null אם התור ריק
     */
    public String processNextAction() {
        // TODO: Implement this method
        // 1. בדוק שהתור לא ריק
        // 2. הוצא פעולה מהתור
        // 3. בצע את הפעולה לפי הסוג שלה
        // 4. בדוק אם הקרב הסתיים
        // 5. רשום ללוג והחזר תיאור
        if (actionQueue.isEmpty()||battleEnded){

            return null;
        }

        BattleAction action=actionQueue.poll();
        String reasult="";

        switch (action.getActionType()){
            case ATTACK :
                int damage=executeAttack(action.getActor(),action.getTarget());
                reasult="The "+action.getActor()+" hit "+action.getTarget()+" for "+damage+" damage";
            break;
            case SPECIAL :
                boolean flag= executeSpecialAbility(action.getActor(), action.getTarget());
                if (flag) {
                    reasult="The "+action.getActor()+" Used his special ability and it worked";
                }
                else {
                    reasult = "The " + action.getActor() + " Used his special ability and it did not work";
                }
            break;
            case USE_ITEM:
                try {
                    boolean used = executeUseItem(action.getActor(), action.getItemName());
                    reasult = action.getActor().getName() + (used ? " uses " + action.getItemName() : " failed to use item.");
                } catch (Exception e) {
                    reasult = action.getActor().getName() + " couldn't find the item.";
                }
                break;
            case DEFEND :
                executeDefend(action.getActor());
                reasult="Charecter "+action.getActor()+" defended himself";
            break;
            case FLEE :
                boolean bye=executeFlee(action.getActor());
                if (bye) {
                    reasult="Charecter "+action.getActor() +" escaped";
                }
                else {
                    reasult = "Charecter "+action.getActor() +" could not escape";
                }
            break;
        }
        checkBattleEnd();
        logMessage(reasult);
        return reasult;
    }
    
    /**
     * TODO: מימוש processAllActions
     * מבצע את כל הפעולות בתור עד שהוא מתרוקן או שהקרב נגמר.
     * 
     * @return רשימה של כל התיאורים של מה שקרה
     */
    public ArrayList<String> processAllActions() {
        ArrayList<String> Actions=new ArrayList<>();
        while (!actionQueue.isEmpty()){

            Actions.add(processNextAction());
        }
        Actions.remove(Actions.size()-1);
        return Actions;
    }
    
    // ============================================================
    // TODO: ביצוע פעולות (Action Execution)
    // ============================================================
    
    /**
     * TODO: מימוש executeAttack
     * מבצע התקפה רגילה.
     * 
     * @param attacker התוקף
     * @param defender המותקף
     * @return הנזק שנגרם
     */
    private int executeAttack(Character attacker, Character defender) {
        // TODO: Implement this method
        int damage= attacker.calculateAttackDamage();
        defender.takeDamage(damage);
        return damage;
    }
    
    /**
     * TODO: מימוש executeSpecialAbility
     * מבצע יכולת מיוחדת.
     * 
     * @param actor המבצע
     * @param target היעד
     * @return true אם הצליח
     */
    private boolean executeSpecialAbility(Character actor, Character target) {
        // TODO: Implement this method
        return actor.useSpecialAbility(target);
    }
    
    /**
     * TODO: מימוש executeUseItem
     * משתמש בפריט.
     * 
     * @param actor המשתמש
     * @param itemName שם הפריט
     * @return true אם הצליח
     * @throws ItemNotFoundException אם הפריט לא נמצא
     */
    private boolean executeUseItem(Character actor, String itemName)
    throws ItemNotFoundException {
        ArrayList<Item>inventory = actor.getInventory();
        for (Item item : inventory) {
            if (item.getName().equals(itemName)) {
                if (item instanceof Potion) {
                    Potion potion = (Potion) item;
                    if (potion.use(actor)) {
                        actor.pushRecentlyUsed(item);
                        return true;
                    }
                }
                return false;
            }
        }
        throw new ItemNotFoundException(itemName);

    }
    
    /**
     * TODO: מימוש executeDefend
     * מבצע פעולת הגנה - מפחית נזק בתור הבא ב-50%.
     * 
     * @param defender המגן
     */
    private void executeDefend(Character defender) {
        // TODO: Implement this method
        // רשום ללוג שהדמות מגינה
        logMessage(defender.getName() + " defending");
    }
    
    /**
     * TODO: מימוש executeFlee
     * מנסה לברוח מהקרב.
     * סיכוי הצלחה = 30% + (רמת שחקן - רמת אויב) * 5%
     * 
     * @param fleeing הבורח
     * @return true אם ההבריחה הצליחה
     */
    private boolean executeFlee(Character fleeing) {
        // TODO: Implement this method
        Random rnd=new Random();
        int persent=5*(getEnemy().getLevel()-fleeing.getLevel())+30;
        if (rnd.nextInt(0,100)<persent){
            return true;
        }
        return false;
    }
    
    // ============================================================
    // TODO: בדיקת סיום קרב
    // ============================================================
    
    /**
     * TODO: מימוש checkBattleEnd
     * בודק אם הקרב הסתיים וקובע מנצח.
     */
    private void checkBattleEnd() {
        // TODO: Implement this method
        // בדוק אם אחד הצדדים מת
        if (!player.isAlive()) {
            winner = enemy;
            battleEnded = true;
            logMessage(enemy.getName() + " wins the battle!");
        } else if (!enemy.isAlive()) {
            battleEnded = true;
            winner = player;
            logMessage(player.getName() + " wins the battle!");
        }


    }
    
    // ============================================================
    // TODO: מיון פעולות לפי עדיפות (שימוש במחלקה אנונימית)
    // ============================================================
    
    /**
     * TODO: מימוש sortActionsByPriority
     * ממיין רשימת פעולות לפי עדיפות (גבוה לנמוך).
     * השתמש ב-Comparator כמחלקה אנונימית!
     * 
     * @param actions רשימת הפעולות למיון
     */
    public void sortActionsByPriority(ArrayList<BattleAction> actions) {
        // TODO: Implement this method using anonymous class
        // צור Comparator<BattleAction> כמחלקה אנונימית
        // השתמש ב-actions.sort(comparator)
        Comparator<BattleAction> comparator=new Comparator<BattleAction>() {
            @Override
            public int compare(BattleAction o1, BattleAction o2) {
                return Integer.compare(o1.getPriority(), o2.getPriority());
            }
        };
        actions.sort(comparator);
        throw new UnsupportedOperationException("Not implemented yet");
    }
    
    /**
     * TODO: מימוש getActionsFilteredBy
     * מסנן פעולות לפי תנאי מסוים.
     * השתמש בממשק פונקציונלי!
     * 
     * @param actions רשימת הפעולות
     * @param filter הפילטר (ממשק עם מתודת test)
     * @return רשימה מסוננת
     */
    public ArrayList<BattleAction> getActionsFilteredBy(
            ArrayList<BattleAction> actions, ActionFilter filter) {
        // TODO: Implement this method
        ArrayList<BattleAction> Filtered=new ArrayList<BattleAction>();
        for (int i = 0; i < actions.size(); i++) {
            if (filter.test(actions.get(i))){
                Filtered.add(actions.get(i));
            }
        }
        return Filtered;

    }
    
    /**
     * ממשק פונקציונלי לסינון פעולות.
     */
    public interface ActionFilter {
        boolean test(BattleAction action);
    }
    
    // ============================================================
    // Utility Methods
    // ============================================================
    
    private void logMessage(String message) {
        battleLog.add(message);
        System.out.println(message);
    }
    
    // Getters
    public Character getPlayer() {
        return player;
    }
    
    public Character getEnemy() {
        return enemy;
    }
    
    public boolean isBattleEnded() {
        return battleEnded;
    }
    
    public Character getWinner() {
        return winner;
    }
    
    public ArrayList<String> getBattleLog() {
        return new ArrayList<>(battleLog);
    }
    
    public int getQueueSize() {
        return actionQueue.size();
    }
    
    public boolean isQueueEmpty() {
        return actionQueue.isEmpty();
    }
}
