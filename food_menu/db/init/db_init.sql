CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- tbl_menu
create table tbl_menu(
    menu_id uuid default gen_random_uuid(),
    menu_title varchar(50) not null,
    menu_description varchar(50) not null,
    menu_created_at timestamp not null,
    CONSTRAINT tbl_menu_pk primary key (menu_id)
);

-- tbl_food_type
create table tbl_food_type(
    food_type_id uuid default gen_random_uuid(),
    food_type_name varchar(60) not null,
    active boolean not null default true,
    CONSTRAINT tbl_food_type_pk primary key (food_type_id)
);

-- tbl_menu_food_type
create table tbl_menu_food_type(
    menu_id uuid not null,
    food_type_id uuid not null,
    CONSTRAINT tbl_menu_food_type_pk primary key (menu_id, food_type_id),
    CONSTRAINT tbl_menu_food_type_fk_menu_id foreign key (menu_id) references tbl_menu(menu_id),
    CONSTRAINT tbl_menu_food_type_fk_food_type_id foreign key (food_type_id) references tbl_food_type(food_type_id)
);

-- tbl_food
create table tbl_food(
    food_id uuid default gen_random_uuid(),
    food_name varchar(100) not null,
    food_type_id uuid not null,
    food_price decimal(10,2) not null,
    active boolean not null default true,
    CONSTRAINT tbl_food_pk primary key (food_id),
    CONSTRAINT tbl_food_fk_food_type_id foreign key (food_type_id) references tbl_food_type(food_type_id)
);

-- tbl_ingredient
create table tbl_ingredient(
    ingredient_id uuid default gen_random_uuid(),
    ingredient_name varchar(100) not null,
    ingredient_weight_kg decimal(10,2) not null,
    CONSTRAINT tbl_ingredient_pk primary key (ingredient_id)
);

-- tbl_food_ingredient
create table tbl_food_ingredient(
    food_id uuid not null,
    ingredient_id uuid not null,
    CONSTRAINT tbl_food_ingredient_pk primary key (food_id, ingredient_id),
    CONSTRAINT tbl_food_ingredient_fk_food_id foreign key (food_id) references tbl_food(food_id),
    CONSTRAINT tbl_food_ingredient_fk_ingredient_id foreign key (ingredient_id) references tbl_ingredient(ingredient_id)
);
