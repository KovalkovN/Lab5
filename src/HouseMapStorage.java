import java.util.*;

public class HouseMapStorage extends BaseStorage implements Iterable<House> {

    private Map<Integer, House> map = new TreeMap<>();

    @Override
    public void add(House house) {
        map.put(house.getId(), house);
    }

    @Override
    public House getById(int id) {
        return map.get(id);
    }

    @Override
    public boolean update(int id, House updatedHouse) {
        if (map.containsKey(id)) {
            updatedHouse.setId(id);
            map.put(id, updatedHouse);
            return true;
        }
        return false;
    }

    @Override
    public boolean remove(int id) {
        return map.remove(id) != null;
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public Collection<House> getAll() {
        return map.values();
    }

    public Map<Integer, House> getMap() {
        return map;
    }

    @Override
    public Iterator<House> iterator() {
        return map.values().iterator();
    }
}
