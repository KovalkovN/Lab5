import java.util.*;

public class HouseListStorage extends BaseStorage implements Iterable<House> {

    private List<House> list = new ArrayList<>();

    @Override
    public void add(House house) {
        list.add(house);
    }

    @Override
    public House getById(int id) {
        for (House house : list) {
            if (house.getId() == id) {
                return house;
            }
        }
        return null;
    }

    @Override
    public boolean update(int id, House updatedHouse) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                updatedHouse.setId(id);
                list.set(i, updatedHouse);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean remove(int id) {
        Iterator<House> iterator = list.iterator();
        while (iterator.hasNext()) {
            House house = iterator.next();
            if (house.getId() == id) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    @Override
    public void clear() {
        list.clear();
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public Collection<House> getAll() {
        return list;
    }

    public List<House> getList() {
        return list;
    }

    public void sort(Comparator<House> comparator) {
        Collections.sort(list, comparator);
    }

    @Override
    public Iterator<House> iterator() {
        return list.iterator();
    }
}
