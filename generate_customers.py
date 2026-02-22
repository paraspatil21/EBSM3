
import random

first_names = ["Sagar", "Rohit", "Pratik", "Amol", "Nikhil", "Mahesh", "Yogesh", "Sanket", "Ganesh", "Swapnil", 
               "Abhijit", "Ajinkya", "Akash", "Aniket", "Ashwin", "Bhushan", "Chetan", "Digvijay", "Dinesh", "Gaurav",
               "Harshal", "Indrajeet", "Jayesh", "Ketan", "Manoj", "Mayur", "Nitin", "Omkar", "Pankaj", "Prasad",
               "Rahul", "Rajesh", "Rohan", "Sandeep", "Saurabh", "Shubham", "Tejas", "Tushar", "Umesh", "Vaibhav",
               "Vikram", "Vinay", "Vishal", "Vivek", "Yash", "Aditya", "Anant", "Arjun", "Balaji", "Deepak"]

middle_names = ["Vishwas", "Anil", "Sunil", "Rajendra", "Dattatray", "Sanjay", "Vilas", "Ramesh", "Dilip", "Shankar",
                "Vijay", "Vitthal", "Pandurang", "Maruti", "Laxman", "Namdeo", "Baban", "Kisan", "Mahadeo", "Ramdas",
                "Arjun", "Baburao", "Chandrakant", "Dnyaneshwar", "Eknath", "Gajanan", "Hanumant", "Jagannath", "Kashinath", "Murlidhar",
                "Narayan", "Prabhakar", "Raghunath", "Sitaram", "Tukaram", "Uday", "Vasant", "Waman", "Yadav", "Zunjar"]

surnames = ["Patil", "Shinde", "Jadhav", "Pawar", "Chavan", "Deshmukh", "Kadam", "Bhosale", "More", "Salunkhe",
            "Mane", "Wagh", "Thorat", "Nikam", "Gaikwad", "Suryavanshi", "Kale", "Ghadge", "Sawant", "Zende",
            "Zad", "Yadav", "Walunj", "Vichare", "Utekar", "Ubale", "Tambe", "Shirke", "Shelke", "Shedge",
            "Sawant", "Sane", "Rane", "Rakshe", "Pujari", "Pisale", "Phadtare", "Patole", "Patankar", "Panchal"]

villages = ["Sangli", "Miraj", "Kupwad", "Ashta", "Islampur", "Walwa", "Kadegaon", "Shirala", "Tasgaon", "Vita", 
            "Palus", "Kavthe Mahankal", "Atpadi", "Jat", "Borgaon", "Takari", "Peth", "Aruneshwar", "Kavathe", "Valva"]

areas = ["Near Ganpati Mandir", "Gavthan Area", "Market Yard Road", "Shivaji Chowk", "Near ZP School", "Station Road",
         "Near Main Hospital", "College Road", "Industrial Estate", "Near Hanuman Temple"]

sql_file = "c:\\Users\\admin\\Downloads\\Electricity_Billing_System-master\\Electricity_Billing_System-master\\insert_customers.sql"

with open(sql_file, "w") as f:
    f.write("USE ebs;\n")
    f.write("DROP TABLE IF EXISTS customer;\n")
    f.write("""CREATE TABLE customer (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    meter_number VARCHAR(20) UNIQUE,
    address VARCHAR(200),
    city VARCHAR(100),
    district VARCHAR(100),
    state VARCHAR(100),
    email VARCHAR(100),
    phone VARCHAR(15)
) ENGINE=InnoDB;\n\n""")
    
    used_names = set()
    
    for i in range(100):
        meter_no = 1001 + i
        
        # Ensure unique names
        while True:
            fn = random.choice(first_names)
            mn = random.choice(middle_names)
            sn = random.choice(surnames)
            full_name = f"{fn} {mn} {sn}"
            if full_name not in used_names:
                used_names.add(full_name)
                break
        
        village = random.choice(villages)
        area = random.choice(areas)
        address = f"{area}, {village} Road"
        district = "Sangli"
        state = "Maharashtra"
        email = f"{fn.lower()}.{sn.lower()}@gmail.com"
        phone = f"{random.choice(['9', '8', '7'])}{''.join([str(random.randint(0,9)) for _ in range(9)])}"
        
        f.write(f"INSERT INTO customer (name, meter_number, address, city, district, state, email, phone) VALUES ('{full_name}', '{meter_no}', '{address}', '{village}', '{district}', '{state}', '{email}', '{phone}');\n")

print("SQL script generated.")
