package com.guideride.app.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.guideride.app.model.Admin;
import com.guideride.app.model.Booking;
import com.guideride.app.model.Car;
import com.guideride.app.model.Customer;
import com.guideride.app.model.Guide;
import com.guideride.app.model.Payment;
import com.guideride.app.model.Role;
import com.guideride.app.model.Trip;
import com.guideride.app.repository.AdminRepository;
import com.guideride.app.repository.BookingRepository;
import com.guideride.app.repository.CarRepository;
import com.guideride.app.repository.CustomerRepository;
import com.guideride.app.repository.GuideRepository;
import com.guideride.app.repository.PaymentRepository;
import com.guideride.app.repository.TripRepository;

@Configuration
public class DataSeeder {

	@Bean
	CommandLineRunner seedDemoData(
			CustomerRepository customerRepository,
			AdminRepository adminRepository,
			CarRepository carRepository,
			GuideRepository guideRepository,
			TripRepository tripRepository,
			BookingRepository bookingRepository,
			PaymentRepository paymentRepository,
			PasswordEncoder passwordEncoder) {
		return args -> {
			seedAdmin(customerRepository, adminRepository, passwordEncoder);
			seedCustomers(customerRepository, passwordEncoder);
			seedCars(carRepository);
			seedGuides(guideRepository);
			seedTrips(tripRepository);
			seedBookingsAndPayments(customerRepository, carRepository, guideRepository, tripRepository, bookingRepository, paymentRepository);
		};
	}

	private void seedAdmin(CustomerRepository customerRepository, AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
		String defaultAdminUsername = "admin";
		String defaultAdminEmail = "admin@guideride.local";
		String defaultAdminPassword = "Admin@123";

		if (customerRepository.findBycustName(defaultAdminUsername).isEmpty()
				&& customerRepository.findByEmail(defaultAdminEmail).isEmpty()) {
			Customer adminCustomer = new Customer();
			adminCustomer.setCustName(defaultAdminUsername);
			adminCustomer.setcNum("9999999999");
			adminCustomer.setEmail(defaultAdminEmail);
			adminCustomer.setPassword(passwordEncoder.encode(defaultAdminPassword));
			adminCustomer.setDob(LocalDate.of(2000, 1, 1));
			adminCustomer.setAddressId(1);
			adminCustomer.setRole(Role.ADMIN);
			customerRepository.save(adminCustomer);
		}

		if (adminRepository.findByAdminName(defaultAdminUsername).isEmpty()) {
			Admin admin = new Admin();
			admin.setAdminName(defaultAdminUsername);
			admin.setAdminEmail(defaultAdminEmail);
			admin.setAdminPassword(passwordEncoder.encode(defaultAdminPassword));
			admin.setAdminRole(Role.ADMIN.name());
			adminRepository.save(admin);
		}
	}

	private void seedCustomers(CustomerRepository customerRepository, PasswordEncoder passwordEncoder) {
		createCustomerIfMissing(customerRepository, passwordEncoder, "demo", "9876543210", "demo@guideride.local", "Demo@123", LocalDate.of(1998, 4, 21), 101);
		createCustomerIfMissing(customerRepository, passwordEncoder, "riya", "8765432109", "riya@guideride.local", "Riya@123", LocalDate.of(1997, 9, 14), 102);
		createCustomerIfMissing(customerRepository, passwordEncoder, "arjun", "7654321098", "arjun@guideride.local", "Arjun@123", LocalDate.of(1995, 12, 3), 103);
	}

	private void createCustomerIfMissing(
			CustomerRepository customerRepository,
			PasswordEncoder passwordEncoder,
			String username,
			String phone,
			String email,
			String password,
			LocalDate dob,
			int addressId) {
		if (customerRepository.findBycustName(username).isPresent() || customerRepository.findByEmail(email).isPresent()) {
			return;
		}

		Customer customer = new Customer();
		customer.setCustName(username);
		customer.setcNum(phone);
		customer.setEmail(email);
		customer.setPassword(passwordEncoder.encode(password));
		customer.setDob(dob);
		customer.setAddressId(addressId);
		customer.setRole(Role.CUSTOMER);
		customerRepository.save(customer);
	}

	private void seedCars(CarRepository carRepository) {
		if (carRepository.count() == 0) {
			carRepository.saveAll(List.of(
					buildCar("Swift Dzire", "MH12AB1234", "Aarav Travels", "Available", 1800.0, "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e7/Suzuki_Dzire_II_1.2_GLX_Hybrid_Arctic_White_Pearl.jpg/1920px-Suzuki_Dzire_II_1.2_GLX_Hybrid_Arctic_White_Pearl.jpg"),
					buildCar("Toyota Innova", "MH14CD5678", "Western Wheels", "Available", 3200.0, ""),
					buildCar("Mahindra XUV700", "DL8CAF9012", "Prime Mobility", "Booked", 4100.0, ""),
					buildCar("Hyundai Verna", "KA05MN3456", "City Ride Co.", "Available", 2500.0, "")));
		}
	}

	private Car buildCar(String name, String number, String owner, String status, Double fare, String imgUrl) {
		Car car = new Car();
		car.setCarName(name);
		car.setCarNo(number);
		car.setCarOwner(owner);
		car.setCarStatus(status);
		car.setCarFair(fare);
		car.setImgUrl(imgUrl);
		return car;
	}

	private void seedGuides(GuideRepository guideRepository) {
		if (guideRepository.count() > 0) {
			return;
		}

		guideRepository.saveAll(List.of(
				buildGuide("Neha Patil", "5 years in heritage tours", 900.0, "Available", 4.7),
				buildGuide("Rohan Deshmukh", "8 years in mountain routes", 1100.0, "Available", 4.9),
				buildGuide("Sara Khan", "3 years in city tours", 750.0, "Booked", 4.5),
				buildGuide("Vikram Joshi", "10 years in long-distance travel", 1300.0, "Available", 4.8)));
	}

	private Guide buildGuide(String name, String experience, Double fare, String status, Double rating) {
		Guide guide = new Guide();
		guide.setName(name);
		guide.setExperience(experience);
		guide.setGuideFair(fare);
		guide.setGuideStatus(status);
		guide.setGuideRatings(rating);
		return guide;
	}

	private void seedTrips(TripRepository tripRepository) {
		if (tripRepository.count() > 0) {
			return;
		}

		tripRepository.saveAll(List.of(
				buildTrip("Pune", "Mahabaleshwar", 120, 2),
				buildTrip("Mumbai", "Lonavala", 95, 4),
				buildTrip("Bengaluru", "Mysuru", 145, 3),
				buildTrip("Delhi", "Jaipur", 280, 5)));
	}

	private Trip buildTrip(String start, String end, double km, int people) {
		Trip trip = new Trip();
		trip.setStartLocation(start);
		trip.setEndLocation(end);
		trip.setNumberOfKm(km);
		trip.setNumberOfPeople(people);
		trip.calculateTripFare();
		return trip;
	}

	private void seedBookingsAndPayments(
			CustomerRepository customerRepository,
			CarRepository carRepository,
			GuideRepository guideRepository,
			TripRepository tripRepository,
			BookingRepository bookingRepository,
			PaymentRepository paymentRepository) {
		if (bookingRepository.count() > 0) {
			return;
		}

		List<Customer> customers = customerRepository.findAll().stream()
				.filter(customer -> customer.getRole() == Role.CUSTOMER)
				.sorted(Comparator.comparing(Customer::getCustId))
				.collect(Collectors.toList());
		List<Car> cars = carRepository.findAll().stream()
				.sorted(Comparator.comparing(Car::getCarId))
				.collect(Collectors.toList());
		List<Guide> guides = guideRepository.findAll().stream()
				.sorted(Comparator.comparing(Guide::getId))
				.collect(Collectors.toList());
		List<Trip> trips = tripRepository.findAll().stream()
				.sorted(Comparator.comparing(Trip::getId))
				.collect(Collectors.toList());

		if (customers.isEmpty() || cars.size() < 3 || guides.size() < 3 || trips.size() < 3) {
			return;
		}

		Booking firstBooking = buildBooking(customers.get(0), cars.get(0), guides.get(0), trips.get(0), LocalDateTime.now().minusDays(10), true);
		Booking secondBooking = buildBooking(customers.get(0), cars.get(1), guides.get(1), trips.get(1), LocalDateTime.now().minusDays(4), false);
		Booking thirdBooking = buildBooking(customers.get(Math.min(1, customers.size() - 1)), cars.get(2), guides.get(2), trips.get(2), LocalDateTime.now().minusDays(2), true);

		List<Booking> savedBookings = bookingRepository.saveAll(List.of(firstBooking, secondBooking, thirdBooking));

		if (paymentRepository.count() == 0) {
			Payment firstPayment = buildPayment(savedBookings.get(0), "UPI", savedBookings.get(0).getBookingDate().plusHours(1));
			Payment thirdPayment = buildPayment(savedBookings.get(2), "Credit Card", savedBookings.get(2).getBookingDate().plusHours(2));
			paymentRepository.saveAll(List.of(firstPayment, thirdPayment));
		}
	}

	private Booking buildBooking(Customer customer, Car car, Guide guide, Trip trip, LocalDateTime bookingDate, boolean paid) {
		Booking booking = new Booking();
		booking.setCustomer(customer);
		booking.setCar(car);
		booking.setGuide(guide);
		booking.setTrip(trip);
		booking.setBookingDate(bookingDate);
		booking.setPaid(paid);
		return booking;
	}

	private Payment buildPayment(Booking booking, String paymentMethod, LocalDateTime paymentDate) {
		Payment payment = new Payment();
		payment.setBooking(booking);
		payment.setAmount(booking.calculateTotalPayment());
		payment.setPaymentDate(paymentDate);
		payment.setPaymentMethod(paymentMethod);
		return payment;
	}
}
