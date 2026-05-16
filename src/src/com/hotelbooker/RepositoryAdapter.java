package com.hotelbooker;

import com.hotelbooker.model.Booking;
import com.hotelbooker.model.Guest;
import com.hotelbooker.model.Hotel;
import com.hotelbooker.model.Room;
import com.hotelbooker.util.service.DataProvider;

import java.util.List;

/**
 * RepositoryAdapter bridges the gap between the old repository-based UI
 * and the new service-based architecture.
 * 
 * The UI calls getHotelRepository().getHotels() etc., which now routes through DataProvider.
 * In the future, this can be refactored to use the services directly.
 */
public class RepositoryAdapter {
    
    public List<Hotel> getHotels() {
        return DataProvider.getHotels();
    }

    public List<Room> getRooms() {
        return DataProvider.getRooms();
    }

    public List<Guest> getGuests() {
        return DataProvider.getGuests();
    }

    public List<Booking> getBookings() {
        return DataProvider.getBookings();
    }

    public void addHotel(Hotel hotel) {
        DataProvider.addHotel(hotel);
    }

    public void deleteHotel(int id) {
        DataProvider.deleteHotel(id);
    }

    public void updateHotel(Hotel hotel) {
        DataProvider.updateHotel(hotel);
    }
}
