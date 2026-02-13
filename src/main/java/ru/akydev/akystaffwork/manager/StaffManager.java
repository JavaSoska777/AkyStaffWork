package ru.akydev.akystaffwork.manager;

import org.bukkit.entity.Player;
import ru.akydev.akystaffwork.AkyStaffWork;
import ru.akydev.akystaffwork.database.StaffUser;
import ru.akydev.akystaffwork.database.WorkSession;
import ru.akydev.akystaffwork.utils.CollectionUtils;
import ru.akydev.akystaffwork.utils.TimeFormatter;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class StaffManager {
    
    private final AkyStaffWork plugin;
    private final Map<UUID, WorkSession> activeSessions;
    private final Map<UUID, StaffUser> userCache;
    
    public StaffManager(AkyStaffWork plugin) {
        this.plugin = plugin;
        this.activeSessions = new ConcurrentHashMap<>();
        this.userCache = new ConcurrentHashMap<>();
    }
    
    public CompletableFuture<Boolean> enableWorkMode(Player player) {
        return CompletableFuture.supplyAsync(() -> {
            UUID uuid = player.getUniqueId();
            String username = player.getName();
            
            if (activeSessions.containsKey(uuid)) {
                return false;
            }
            
            try {
                StaffUser user = plugin.getDatabaseManager().getOrCreateUser(uuid.toString(), username).get();
                userCache.put(uuid, user);
                
                WorkSession session = new WorkSession(uuid.toString(), TimeFormatter.getCurrentTimeInSeconds());
                activeSessions.put(uuid, session);
                
                if (user.getFirstWork() == 0) {
                    user.setFirstWork(session.getStartTime());
                }
                user.setLastWork(session.getStartTime());
                
                plugin.getDatabaseManager().saveUser(user).get();
                
                return true;
                
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to enable work mode for " + username, e);
                return false;
            }
        });
    }
    
    public CompletableFuture<Boolean> disableWorkMode(Player player) {
        return CompletableFuture.supplyAsync(() -> {
            UUID uuid = player.getUniqueId();
            String username = player.getName();
            
            WorkSession session = activeSessions.remove(uuid);
            if (session == null) {
                return false;
            }
            
            try {
                session.finishSession();
                
                StaffUser user = userCache.get(uuid);
                if (user == null) {
                    user = plugin.getDatabaseManager().getUser(uuid.toString()).get();
                }
                
                if (user != null) {
                    user.addTime(session.getDuration());
                    plugin.getDatabaseManager().saveUser(user).get();
                }
                
                plugin.getDatabaseManager().saveSession(session).get();
                
                return true;
                
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to disable work mode for " + username, e);
                return false;
            }
        });
    }
    
    public boolean isOnWork(UUID uuid) {
        return activeSessions.containsKey(uuid);
    }
    
    public boolean isOnWork(Player player) {
        return isOnWork(player.getUniqueId());
    }
    
    public WorkSession getActiveSession(UUID uuid) {
        return activeSessions.get(uuid);
    }
    
    public WorkSession getActiveSession(Player player) {
        return getActiveSession(player.getUniqueId());
    }
    
    public StaffUser getUser(UUID uuid) {
        return userCache.get(uuid);
    }
    
    public StaffUser getUser(Player player) {
        return getUser(player.getUniqueId());
    }
    
    public CompletableFuture<StaffUser> loadUser(UUID uuid) {
        return plugin.getDatabaseManager().getUser(uuid.toString()).thenApply(user -> {
            if (user != null) {
                userCache.put(uuid, user);
            }
            return user;
        });
    }
    
    public void disableAllStaff() {
        for (Map.Entry<UUID, WorkSession> entry : activeSessions.entrySet()) {
            WorkSession session = entry.getValue();
            session.finishSession();
            
            plugin.getDatabaseManager().saveSession(session);
            
            StaffUser user = userCache.get(entry.getKey());
            if (user != null) {
                user.addTime(session.getDuration());
                plugin.getDatabaseManager().saveUser(user);
            }
        }
        
        activeSessions.clear();
        userCache.clear();
    }
    
    public Map<UUID, WorkSession> getActiveSessions() {
        return new ConcurrentHashMap<>(activeSessions);
    }
    
    public int getActiveStaffCount() {
        return activeSessions.size();
    }
    
    public CompletableFuture<Long> getTotalWorkTime(UUID uuid) {
        StaffUser cachedUser = userCache.get(uuid);
        if (cachedUser != null) {
            return CompletableFuture.completedFuture(cachedUser.getTotalTime());
        }
        
        return plugin.getDatabaseManager().getUser(uuid.toString()).thenApply(user -> {
            if (user != null) {
                userCache.put(uuid, user);
                return user.getTotalTime();
            }
            return 0L;
        });
    }
    
    public CompletableFuture<Long> getCurrentSessionTime(UUID uuid) {
        WorkSession session = activeSessions.get(uuid);
        if (session != null) {
            return CompletableFuture.completedFuture(TimeFormatter.getCurrentTimeInSeconds() - session.getStartTime());
        }
        return CompletableFuture.completedFuture(0L);
    }
    
    public void updateUserStats(UUID uuid, String punishmentType) {
        StaffUser user = userCache.get(uuid);
        if (user != null) {
            switch (punishmentType.toLowerCase()) {
                case "ban":
                    user.addBan();
                    break;
                case "kick":
                    user.addKick();
                    break;
                case "mute":
                    user.addMute();
                    break;
            }
            plugin.getDatabaseManager().saveUser(user);
        }
    }
    
    public void updateUserStats(Player player, String punishmentType) {
        updateUserStats(player.getUniqueId(), punishmentType);
    }
    
    public CompletableFuture<Integer> getBanCount(UUID uuid) {
        if (plugin.getLiteBansHook().isEnabled()) {
            return plugin.getLiteBansHook().getBanCount(uuid);
        }
        
        StaffUser user = userCache.get(uuid);
        if (user != null) {
            return CompletableFuture.completedFuture(user.getBans());
        }
        
        return plugin.getDatabaseManager().getUser(uuid.toString()).thenApply(dbUser -> {
            if (dbUser != null) {
                userCache.put(uuid, dbUser);
                return dbUser.getBans();
            }
            return 0;
        });
    }
    
    public CompletableFuture<Integer> getMuteCount(UUID uuid) {
        if (plugin.getLiteBansHook().isEnabled()) {
            return plugin.getLiteBansHook().getMuteCount(uuid);
        }
        
        StaffUser user = userCache.get(uuid);
        if (user != null) {
            return CompletableFuture.completedFuture(user.getMutes());
        }
        
        return plugin.getDatabaseManager().getUser(uuid.toString()).thenApply(dbUser -> {
            if (dbUser != null) {
                userCache.put(uuid, dbUser);
                return dbUser.getMutes();
            }
            return 0;
        });
    }
    
    public CompletableFuture<Integer> getKickCount(UUID uuid) {
        if (plugin.getLiteBansHook().isEnabled()) {
            return plugin.getLiteBansHook().getKickCount(uuid);
        }
        
        StaffUser user = userCache.get(uuid);
        if (user != null) {
            return CompletableFuture.completedFuture(user.getKicks());
        }
        
        return plugin.getDatabaseManager().getUser(uuid.toString()).thenApply(dbUser -> {
            if (dbUser != null) {
                userCache.put(uuid, dbUser);
                return dbUser.getKicks();
            }
            return 0;
        });
    }
    
    public CompletableFuture<Integer> getWarningCount(UUID uuid) {
        if (plugin.getLiteBansHook().isEnabled()) {
            return plugin.getLiteBansHook().getWarningCount(uuid);
        }
        
        StaffUser user = userCache.get(uuid);
        if (user != null) {
            return CompletableFuture.completedFuture(0);
        }
        
        return plugin.getDatabaseManager().getUser(uuid.toString()).thenApply(dbUser -> {
            if (dbUser != null) {
                userCache.put(uuid, dbUser);
                return 0;
            }
            return 0;
        });
    }
    
    public CompletableFuture<Long> getTotalPunishmentTime(UUID uuid) {
        if (plugin.getLiteBansHook().isEnabled()) {
            return plugin.getLiteBansHook().getTotalPunishmentTime(uuid);
        }
        
        return CompletableFuture.completedFuture(0L);
    }
}
