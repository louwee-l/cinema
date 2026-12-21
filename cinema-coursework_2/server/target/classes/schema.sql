CREATE TABLE movies (
 id BIGSERIAL PRIMARY KEY, title VARCHAR(180) NOT NULL, genre VARCHAR(80) NOT NULL,
 duration_minutes INTEGER NOT NULL CHECK(duration_minutes > 0), age_rating VARCHAR(10) NOT NULL,
 description TEXT, poster_path VARCHAR(500), status VARCHAR(30) NOT NULL CHECK(status IN ('В прокате','Снят с проката'))
);
CREATE TABLE halls (id BIGSERIAL PRIMARY KEY, name VARCHAR(80) NOT NULL, seat_count INTEGER NOT NULL CHECK(seat_count>0), type VARCHAR(20) NOT NULL CHECK(type IN ('2D','3D','IMAX')));
CREATE TABLE cinema_sessions (id BIGSERIAL PRIMARY KEY, movie_id BIGINT NOT NULL REFERENCES movies(id), hall_id BIGINT NOT NULL REFERENCES halls(id), starts_at TIMESTAMP NOT NULL, ticket_price NUMERIC(10,2) NOT NULL CHECK(ticket_price>=0));
CREATE TABLE clients (id BIGSERIAL PRIMARY KEY, full_name VARCHAR(160) NOT NULL, phone VARCHAR(30) NOT NULL, email VARCHAR(160), birth_date DATE);
CREATE TABLE tickets (id BIGSERIAL PRIMARY KEY, session_id BIGINT NOT NULL REFERENCES cinema_sessions(id), client_id BIGINT NOT NULL REFERENCES clients(id), seat_number INTEGER NOT NULL CHECK(seat_number>0), purchase_date TIMESTAMP NOT NULL, status VARCHAR(20) NOT NULL CHECK(status IN ('Оплачен','Возврат','Бронь')), CONSTRAINT uq_session_seat UNIQUE(session_id,seat_number));
