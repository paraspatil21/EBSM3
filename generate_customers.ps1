
$first_names = "Sagar", "Rohit", "Pratik", "Amol", "Nikhil", "Mahesh", "Yogesh", "Sanket", "Ganesh", "Swapnil", "Abhijit", "Ajinkya", "Akash", "Aniket", "Ashwin", "Bhushan", "Chetan", "Digvijay", "Dinesh", "Gaurav", "Harshal", "Indrajeet", "Jayesh", "Ketan", "Manoj", "Mayur", "Nitin", "Omkar", "Pankaj", "Prasad", "Rahul", "Rajesh", "Rohan", "Sandeep", "Saurabh", "Shubham", "Tejas", "Tushar", "Umesh", "Vaibhav", "Vikram", "Vinay", "Vishal", "Vivek", "Yash", "Aditya", "Anant", "Arjun", "Balaji", "Deepak"
$middle_names = "Vishwas", "Anil", "Sunil", "Rajendra", "Dattatray", "Sanjay", "Vilas", "Ramesh", "Dilip", "Shankar", "Vijay", "Vitthal", "Pandurang", "Maruti", "Laxman", "Namdeo", "Baban", "Kisan", "Mahadeo", "Ramdas", "Arjun", "Baburao", "Chandrakant", "Dnyaneshwar", "Eknath", "Gajanan", "Hanumant", "Jagannath", "Kashinath", "Murlidhar", "Narayan", "Prabhakar", "Raghunath", "Sitaram", "Tukaram", "Uday", "Vasant", "Waman", "Yadav", "Zunjar"
$surnames = "Patil", "Shinde", "Jadhav", "Pawar", "Chavan", "Deshmukh", "Kadam", "Bhosale", "More", "Salunkhe", "Mane", "Wagh", "Thorat", "Nikam", "Gaikwad", "Suryavanshi", "Kale", "Ghadge", "Sawant", "Zende", "Zad", "Yadav", "Walunj", "Vichare", "Utekar", "Ubale", "Tambe", "Shirke", "Shelke", "Shedge", "Sawant", "Sane", "Rane", "Rakshe", "Pujari", "Pisale", "Phadtare", "Patole", "Patankar", "Panchal"
$villages = "Sangli", "Miraj", "Kupwad", "Ashta", "Islampur", "Walwa", "Kadegaon", "Shirala", "Tasgaon", "Vita", "Palus", "Kavthe Mahankal", "Atpadi", "Jat", "Borgaon", "Takari", "Peth", "Aruneshwar", "Kavathe", "Valva"
$areas = "Near Ganpati Mandir", "Gavthan Area", "Market Yard Road", "Shivaji Chowk", "Near ZP School", "Station Road", "Near Main Hospital", "College Road", "Industrial Estate", "Near Hanuman Temple"

$sql = "USE ebs;`nDROP TABLE IF EXISTS customer;`nCREATE TABLE customer (`n    customer_id INT PRIMARY KEY AUTO_INCREMENT,`n    name VARCHAR(100),`n    meter_number VARCHAR(20) UNIQUE,`n    address VARCHAR(200),`n    city VARCHAR(100),`n    district VARCHAR(100),`n    state VARCHAR(100),`n    email VARCHAR(100),`n    phone VARCHAR(15)`n) ENGINE=InnoDB;`n`n"

$used_names = @{}

for ($i = 0; $i -lt 100; $i++) {
    $meter_no = 1001 + $i
    while ($true) {
        $fn = $first_names[(Get-Random -Maximum $first_names.Length)]
        $mn = $middle_names[(Get-Random -Maximum $middle_names.Length)]
        $sn = $surnames[(Get-Random -Maximum $surnames.Length)]
        $full_name = "$fn $mn $sn"
        if (-not $used_names.ContainsKey($full_name)) {
            $used_names[$full_name] = $true
            break
        }
    }
    
    $village = $villages[(Get-Random -Maximum $villages.Length)]
    $area = $areas[(Get-Random -Maximum $areas.Length)]
    $address = "$area, $village Road"
    $district = "Sangli"
    $state = "Maharashtra"
    $email = "$($fn.ToLower()).$($sn.ToLower())@gmail.com"
    $phone = "$( '9', '8', '7' | Get-Random )$(-join (1..9 | ForEach-Object { Get-Random -Minimum 0 -Maximum 10 }))"
    
    $sql += "INSERT INTO customer (name, meter_number, address, city, district, state, email, phone) VALUES ('$full_name', '$meter_no', '$address', '$village', '$district', '$state', '$email', '$phone');`n"
}

$sql | Out-File -FilePath "c:\Users\admin\Downloads\Electricity_Billing_System-master\Electricity_Billing_System-master\insert_customers.sql" -Encoding utf8
